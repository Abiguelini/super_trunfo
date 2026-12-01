package com.ecosupertrunfo.service;

import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.CardPileType;
import com.ecosupertrunfo.domain.CpuDifficulty;
import com.ecosupertrunfo.domain.Deck;
import com.ecosupertrunfo.domain.Game;
import com.ecosupertrunfo.domain.GameCardPile;
import com.ecosupertrunfo.domain.GameRound;
import com.ecosupertrunfo.domain.GameState;
import com.ecosupertrunfo.domain.GameStatus;
import com.ecosupertrunfo.domain.Player;
import com.ecosupertrunfo.domain.RoundOutcome;
import com.ecosupertrunfo.domain.TurnOwner;
import com.ecosupertrunfo.dto.CardResponse;
import com.ecosupertrunfo.dto.CreateGameRequest;
import com.ecosupertrunfo.dto.GameHistoryResponse;
import com.ecosupertrunfo.dto.GameStateResponse;
import com.ecosupertrunfo.dto.PlayRoundRequest;
import com.ecosupertrunfo.dto.RoundResponse;
import com.ecosupertrunfo.repository.CardRepository;
import com.ecosupertrunfo.repository.DeckRepository;
import com.ecosupertrunfo.repository.GameCardPileRepository;
import com.ecosupertrunfo.repository.GameRepository;
import com.ecosupertrunfo.repository.GameRoundRepository;
import com.ecosupertrunfo.repository.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Orquestra persistência e transações das partidas.
 * Toda regra do jogo continua centralizada no GameEngine.
 */
@Service
public class GameService {

    private static final String ANONYMOUS_NICKNAME = "Anônimo";

    private final DeckRepository deckRepository;
    private final CardRepository cardRepository;
    private final PlayerRepository playerRepository;
    private final GameRepository gameRepository;
    private final GameCardPileRepository gameCardPileRepository;
    private final GameRoundRepository gameRoundRepository;
    private final GameEngine gameEngine;
    private final CpuAttributeSelector normalCpuSelector;
    private final Random random = new SecureRandom();
    private final CpuAttributeSelector easyCpuSelector = new RandomCpuSelector(random);

    public GameService(DeckRepository deckRepository,
                       CardRepository cardRepository,
                       PlayerRepository playerRepository,
                       GameRepository gameRepository,
                       GameCardPileRepository gameCardPileRepository,
                       GameRoundRepository gameRoundRepository,
                       GameEngine gameEngine,
                       CpuAttributeSelector normalCpuSelector) {
        this.deckRepository = deckRepository;
        this.cardRepository = cardRepository;
        this.playerRepository = playerRepository;
        this.gameRepository = gameRepository;
        this.gameCardPileRepository = gameCardPileRepository;
        this.gameRoundRepository = gameRoundRepository;
        this.gameEngine = gameEngine;
        this.normalCpuSelector = normalCpuSelector;
    }

    @Transactional
    public GameStateResponse createGame(CreateGameRequest request) {
        Deck deck = deckRepository.findById(request.deckId())
                .orElseThrow(() -> new ResourceNotFoundException("Baralho não encontrado com id: " + request.deckId()));

        List<Card> deckCards = cardRepository.findAllByDeckIdWithAttributesOrderByCode(deck.getId());
        int maxRounds = request.maxRounds() != null ? request.maxRounds() : GameEngine.DEFAULT_MAX_ROUNDS;
        CpuDifficulty difficulty = request.difficulty() != null ? request.difficulty() : CpuDifficulty.NORMAL;

        GameState initialState = gameEngine.startGame(deckCards, deck.getSuperTrumpDefeatedByGroup(), maxRounds, random);

        String nickname = normalizeNickname(request.playerNickname());
        Player player = playerRepository.save(new Player(nickname));

        Game game = gameRepository.save(
                new Game(deck, player, initialState.getSuperTrumpDefeatedByGroup(), maxRounds, difficulty));

        // Persiste as 32 cartas com posição exata (0..15 para PLAYER e 0..15 para CPU)
        List<GameCardPile> piles = new ArrayList<>(deckCards.size());
        addPileEntries(piles, game, initialState.getPlayerCards(), CardPileType.PLAYER);
        addPileEntries(piles, game, initialState.getCpuCards(), CardPileType.CPU);
        gameCardPileRepository.saveAll(piles);

        return buildGameStateResponse(game, initialState);
    }

    @Transactional(readOnly = true)
    public GameStateResponse getGameState(Long gameId) {
        Game game = findGameOrThrow(gameId);
        List<Card> deckCards = cardRepository.findAllByDeckIdWithAttributesOrderByCode(game.getDeck().getId());
        List<GameCardPile> persistedPiles = gameCardPileRepository.findAllByGameIdOrderByPositionAsc(gameId);

        GameState state = reconstructGameState(game, deckCards, persistedPiles);
        return buildGameStateResponse(game, state);
    }

    @Transactional
    public RoundResponse playRound(Long gameId, PlayRoundRequest request) {
        Game game = findGameOrThrow(gameId);

        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            throw new GameConflictException("A partida já foi encerrada (status: " + game.getStatus() + ").");
        }

        Long attributeId = request != null ? request.attributeId() : null;
        Integer expectedRoundNumber = request != null ? request.expectedRoundNumber() : null;

        int nextRoundNumber = game.getRoundCount() + 1;
        if (expectedRoundNumber != null && expectedRoundNumber != nextRoundNumber) {
            throw new GameConflictException(
                    "Conflito de rodada: esperado rodada " + expectedRoundNumber
                            + ", mas a próxima rodada da partida é " + nextRoundNumber + ".");
        }

        // Valida coerência entre turno atual e envio (ou omissão) de attributeId
        if (game.getCurrentTurn() == TurnOwner.PLAYER && attributeId == null) {
            throw new InvalidGameActionException("É a vez do jogador: informe attributeId para disputar a rodada.");
        }
        if (game.getCurrentTurn() == TurnOwner.CPU && attributeId != null) {
            throw new GameConflictException("É a vez do computador: envie a requisição sem attributeId.");
        }

        List<Card> deckCards = cardRepository.findAllByDeckIdWithAttributesOrderByCode(game.getDeck().getId());
        List<GameCardPile> persistedPiles = gameCardPileRepository.findAllByGameIdOrderByPositionAsc(gameId);
        GameState state = reconstructGameState(game, deckCards, persistedPiles);

        RoundOutcome outcome;
        try {
            if (game.getCurrentTurn() == TurnOwner.PLAYER) {
                outcome = gameEngine.playPlayerTurn(state, attributeId);
            } else {
                CpuAttributeSelector selector = game.getDifficulty() == CpuDifficulty.EASY
                        ? easyCpuSelector
                        : normalCpuSelector;
                outcome = gameEngine.playCpuTurn(state, deckCards, selector);
            }
        } catch (IllegalArgumentException ex) {
            throw new InvalidGameActionException(ex.getMessage());
        } catch (IllegalStateException ex) {
            throw new GameConflictException(ex.getMessage());
        }

        // Atualiza e faz flush da entidade Game PRIMEIRO:
        // Se duas threads disputarem a mesma rodada ao mesmo tempo, o UPDATE com WHERE version = ?
        // falha imediatamente com ObjectOptimisticLockingFailureException (-> 409 Conflict) antes de
        // mexer em game_card_piles ou game_rounds, evitando deadlocks ou erro de chave única.
        game.applyState(state);
        gameRepository.saveAndFlush(game);

        // Atualiza pile e position das 32 linhas existentes preservando a ordem exata das filas
        syncCardPiles(persistedPiles, state);
        gameCardPileRepository.saveAll(persistedPiles);

        gameRoundRepository.save(new GameRound(game, outcome));

        GameStateResponse updatedState = buildGameStateResponse(game, state);
        return RoundResponse.from(outcome, updatedState);
    }

    @Transactional(readOnly = true)
    public GameHistoryResponse getGameHistory(Long gameId) {
        Game game = findGameOrThrow(gameId);
        List<GameRound> rounds = gameRoundRepository.findAllByGameIdWithDetailsOrderByRoundNumberAsc(gameId);
        return GameHistoryResponse.from(game, rounds);
    }

    private Game findGameOrThrow(Long gameId) {
        return gameRepository.findByIdWithDeckAndPlayer(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Partida não encontrada com id: " + gameId));
    }

    private String normalizeNickname(String rawNickname) {
        if (rawNickname == null || rawNickname.trim().isEmpty()) {
            return ANONYMOUS_NICKNAME;
        }
        return rawNickname.trim();
    }

    private GameState reconstructGameState(Game game, List<Card> deckCards, List<GameCardPile> persistedPiles) {
        // Mapa id -> Card já carregada com os 5 atributos via JOIN FETCH (evita N+1 e lazy loading)
        Map<Long, Card> cardsById = deckCards.stream()
                .collect(Collectors.toMap(Card::getId, Function.identity()));

        List<Card> playerCards = new ArrayList<>();
        List<Card> cpuCards = new ArrayList<>();
        List<Card> tiePile = new ArrayList<>();

        // persistedPiles já vem ordenado por position ASC do banco
        for (GameCardPile entry : persistedPiles) {
            Card card = cardsById.get(entry.getCard().getId());
            switch (entry.getPile()) {
                case PLAYER -> playerCards.add(card);
                case CPU -> cpuCards.add(card);
                case TIE_PILE -> tiePile.add(card);
            }
        }

        Set<Long> validAttributeIds = new LinkedHashSet<>();
        if (!deckCards.isEmpty()) {
            deckCards.getFirst().getAttributeValues()
                    .forEach(av -> validAttributeIds.add(av.getAttribute().getId()));
        }

        return new GameState(
                playerCards,
                cpuCards,
                tiePile,
                validAttributeIds,
                game.getSuperTrumpDefeatedByGroup(),
                game.getMaxRounds(),
                game.getCurrentTurn(),
                game.getStatus(),
                game.getWinner(),
                game.getFinishReason(),
                game.getRoundCount()
        );
    }

    private void addPileEntries(List<GameCardPile> target, Game game, List<Card> cards, CardPileType pileType) {
        for (int pos = 0; pos < cards.size(); pos++) {
            target.add(new GameCardPile(game, cards.get(pos), pileType, pos));
        }
    }

    private void syncCardPiles(List<GameCardPile> persistedPiles, GameState state) {
        Map<Long, GameCardPile> byCardId = new HashMap<>(persistedPiles.size());
        for (GameCardPile entry : persistedPiles) {
            byCardId.put(entry.getCard().getId(), entry);
        }

        updatePilePositions(byCardId, state.getPlayerCards(), CardPileType.PLAYER);
        updatePilePositions(byCardId, state.getCpuCards(), CardPileType.CPU);
        updatePilePositions(byCardId, state.getTiePile(), CardPileType.TIE_PILE);
    }

    private void updatePilePositions(Map<Long, GameCardPile> byCardId, List<Card> cards, CardPileType pileType) {
        for (int pos = 0; pos < cards.size(); pos++) {
            GameCardPile entry = byCardId.get(cards.get(pos).getId());
            entry.moveTo(pileType, pos);
        }
    }

    private GameStateResponse buildGameStateResponse(Game game, GameState state) {
        Card topPlayerCard = state.peekPlayerCard();
        CardResponse playerTopCardDto = topPlayerCard != null ? CardResponse.from(topPlayerCard) : null;

        return GameStateResponse.from(
                game,
                state.getPlayerCardCount(),
                state.getCpuCardCount(),
                state.getTiePileSize(),
                playerTopCardDto
        );
    }
}
