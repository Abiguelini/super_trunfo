package com.ecosupertrunfo.service;

import com.ecosupertrunfo.domain.Attribute;
import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.CardAttributeValue;
import com.ecosupertrunfo.domain.FinishReason;
import com.ecosupertrunfo.domain.GameState;
import com.ecosupertrunfo.domain.GameStatus;
import com.ecosupertrunfo.domain.RoundOutcome;
import com.ecosupertrunfo.domain.RoundResult;
import com.ecosupertrunfo.domain.TurnOwner;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * Motor puro das regras do Eco Super Trunfo (sem acesso direto ao banco).
 *
 * Responsabilidades:
 * - Embaralhar e distribuir as cartas igualmente entre jogador e computador;
 * - Resolver cada rodada (regra do Super Trunfo configurável + comparação por higherWins);
 * - Gerenciar empates, acumulação de monte, ordem das cartas recebidas, turno e fim de partida
 *   (por falta de cartas ou por limite configurável maxRounds).
 */
@Service
public class GameEngine {

    public static final int DEFAULT_MAX_ROUNDS = 50;

    public GameState startGame(List<Card> deckCards, String superTrumpDefeatedByGroup, Random random) {
        return startGame(deckCards, superTrumpDefeatedByGroup, DEFAULT_MAX_ROUNDS, random);
    }

    public GameState startGame(List<Card> deckCards,
                               String superTrumpDefeatedByGroup,
                               int maxRounds,
                               Random random) {
        validateDeckForStart(deckCards, superTrumpDefeatedByGroup, maxRounds, random);

        List<Card> shuffled = new ArrayList<>(deckCards);
        Collections.shuffle(shuffled, random);

        int half = shuffled.size() / 2;
        List<Card> playerHand = shuffled.subList(0, half);
        List<Card> cpuHand = shuffled.subList(half, shuffled.size());

        Set<Long> validAttributeIds = extractAttributeIds(deckCards.getFirst());

        return new GameState(
                playerHand,
                cpuHand,
                List.of(),
                validAttributeIds,
                superTrumpDefeatedByGroup.trim().toUpperCase(),
                maxRounds,
                TurnOwner.PLAYER,
                GameStatus.IN_PROGRESS,
                null,
                0
        );
    }

    /**
     * Atalho para jogada do jogador humano (valida que é a vez de PLAYER).
     */
    public RoundOutcome playPlayerTurn(GameState state, Long attributeId) {
        return playRound(state, TurnOwner.PLAYER, attributeId);
    }

    /**
     * Atalho para jogada do computador (valida que é a vez de CPU e escolhe o atributo via selector).
     */
    public RoundOutcome playCpuTurn(GameState state, List<Card> deckCards, CpuAttributeSelector selector) {
        Objects.requireNonNull(state, "O estado da partida não pode ser nulo.");
        Objects.requireNonNull(selector, "O seletor de atributo do computador não pode ser nulo.");
        validateGameInProgressAndTurn(state, TurnOwner.CPU);

        Card cpuTopCard = state.peekCpuCard();
        Attribute chosen = selector.chooseAttribute(cpuTopCard, deckCards);
        return playRound(state, TurnOwner.CPU, chosen.getId());
    }

    /**
     * Resolve exatamente uma rodada, validando estado, turno e pertencimento do atributo ao baralho.
     */
    public RoundOutcome playRound(GameState state, TurnOwner actor, Long attributeId) {
        Objects.requireNonNull(state, "O estado da partida não pode ser nulo.");
        Objects.requireNonNull(actor, "O autor da jogada não pode ser nulo.");

        validateGameInProgressAndTurn(state, actor);

        if (!state.hasAttribute(attributeId)) {
            throw new IllegalArgumentException(
                    "Atributo inválido ou não pertence ao baralho da partida: " + attributeId);
        }

        Card playerCard = state.drawPlayerCard();
        Card cpuCard = state.drawCpuCard();
        if (playerCard == null || cpuCard == null) {
            throw new IllegalStateException("Não há cartas suficientes nas mãos para disputar a rodada.");
        }

        CardAttributeValue playerAttrValue = getAttributeValueOrThrow(playerCard, attributeId);
        CardAttributeValue cpuAttrValue = getAttributeValueOrThrow(cpuCard, attributeId);
        Attribute chosenAttribute = playerAttrValue.getAttribute();
        BigDecimal playerValue = playerAttrValue.getNumericValue();
        BigDecimal cpuValue = cpuAttrValue.getNumericValue();

        ComparisonOutcome comparison = compareCards(
                playerCard,
                cpuCard,
                chosenAttribute,
                playerValue,
                cpuValue,
                state.getSuperTrumpDefeatedByGroup()
        );

        int roundNumber = state.incrementRoundCount();
        Card winnerCard = applyRoundResult(state, comparison.result(), playerCard, cpuCard);

        evaluateEndOfGame(state, comparison.result());

        return new RoundOutcome(
                roundNumber,
                actor,
                playerCard,
                cpuCard,
                chosenAttribute,
                playerValue,
                cpuValue,
                comparison.result(),
                comparison.decidedBySuperTrump(),
                winnerCard,
                state.getTiePileSize(),
                state.getPlayerCardCount(),
                state.getCpuCardCount(),
                state.getCurrentTurn(),
                state.getStatus(),
                state.getWinner(),
                state.getFinishReason()
        );
    }

    private void validateDeckForStart(List<Card> deckCards,
                                      String superTrumpDefeatedByGroup,
                                      int maxRounds,
                                      Random random) {
        if (deckCards == null || deckCards.size() < 2 || deckCards.size() % 2 != 0) {
            throw new IllegalArgumentException("O baralho precisa ter quantidade par de cartas (mínimo 2).");
        }
        if (superTrumpDefeatedByGroup == null || superTrumpDefeatedByGroup.isBlank()) {
            throw new IllegalArgumentException("O grupo que vence o Super Trunfo deve ser informado.");
        }
        if (maxRounds < 1) {
            throw new IllegalArgumentException("maxRounds deve ser maior ou igual a 1.");
        }
        Objects.requireNonNull(random, "Random não pode ser nulo.");

        Set<String> seenCodes = new HashSet<>();
        Set<Long> expectedAttributes = extractAttributeIds(deckCards.getFirst());
        if (expectedAttributes.isEmpty()) {
            throw new IllegalArgumentException("As cartas do baralho precisam possuir atributos.");
        }

        for (Card card : deckCards) {
            if (!seenCodes.add(card.getCode())) {
                throw new IllegalArgumentException("Baralho contém carta duplicada: " + card.getCode());
            }
            if (!extractAttributeIds(card).equals(expectedAttributes)) {
                throw new IllegalArgumentException("Carta " + card.getCode() + " não possui o mesmo conjunto de atributos do baralho.");
            }
        }
    }

    private void validateGameInProgressAndTurn(GameState state, TurnOwner actor) {
        if (state.getStatus() != GameStatus.IN_PROGRESS) {
            throw new IllegalStateException("A partida já foi encerrada (status: " + state.getStatus() + ").");
        }
        if (state.getCurrentTurn() != actor) {
            throw new IllegalStateException(
                    "Não é a vez de " + actor + ". Turno atual: " + state.getCurrentTurn() + ".");
        }
    }

    private Set<Long> extractAttributeIds(Card card) {
        Set<Long> ids = new LinkedHashSet<>();
        for (CardAttributeValue av : card.getAttributeValues()) {
            ids.add(av.getAttribute().getId());
        }
        return ids;
    }

    private CardAttributeValue getAttributeValueOrThrow(Card card, Long attributeId) {
        return card.getAttributeValues().stream()
                .filter(av -> attributeId.equals(av.getAttribute().getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Carta " + card.getCode() + " não possui o atributo id=" + attributeId));
    }

    private ComparisonOutcome compareCards(Card playerCard,
                                           Card cpuCard,
                                           Attribute attribute,
                                           BigDecimal playerValue,
                                           BigDecimal cpuValue,
                                           String defeatedByGroup) {
        // 1. Regra do Super Trunfo avaliada primeiro: vence qualquer carta, exceto o grupo configurado (padrão 'A')
        if (playerCard.isSuperTrump() && !cpuCard.isSuperTrump()) {
            boolean defeated = defeatedByGroup.equalsIgnoreCase(cpuCard.getCardGroup());
            return new ComparisonOutcome(defeated ? RoundResult.CPU_WIN : RoundResult.PLAYER_WIN, true);
        }
        if (cpuCard.isSuperTrump() && !playerCard.isSuperTrump()) {
            boolean defeated = defeatedByGroup.equalsIgnoreCase(playerCard.getCardGroup());
            return new ComparisonOutcome(defeated ? RoundResult.PLAYER_WIN : RoundResult.CPU_WIN, true);
        }

        // 2. Comparação numérica usando BigDecimal.compareTo (trata 1.0 e 1.0000 como iguais)
        int comparison = playerValue.compareTo(cpuValue);
        if (comparison == 0) {
            return new ComparisonOutcome(RoundResult.DRAW, false);
        }

        boolean playerWins = attribute.isHigherWins() ? comparison > 0 : comparison < 0;
        return new ComparisonOutcome(playerWins ? RoundResult.PLAYER_WIN : RoundResult.CPU_WIN, false);
    }

    private Card applyRoundResult(GameState state, RoundResult result, Card playerCard, Card cpuCard) {
        if (result == RoundResult.DRAW) {
            // No empate, as duas cartas entram no monte acumulado e o dono do turno mantém a vez
            state.addToTiePile(playerCard, cpuCard);
            return null;
        }

        // Ordem exata em que o vencedor recebe as cartas no fim da pilha:
        // 1) Cartas do monte de empate (na ordem em que entraram);
        // 2) Própria carta jogada pelo vencedor;
        // 3) Carta do adversário.
        List<Card> wonCards = new ArrayList<>(state.drainTiePile());

        if (result == RoundResult.PLAYER_WIN) {
            wonCards.add(playerCard);
            wonCards.add(cpuCard);
            state.addCardsToPlayerBottom(wonCards);
            state.setCurrentTurn(TurnOwner.PLAYER);
            return playerCard;
        }

        wonCards.add(cpuCard);
        wonCards.add(playerCard);
        state.addCardsToCpuBottom(wonCards);
        state.setCurrentTurn(TurnOwner.CPU);
        return cpuCard;
    }

    private void evaluateEndOfGame(GameState state, RoundResult lastRoundResult) {
        boolean playerEmpty = state.getPlayerCardCount() == 0;
        boolean cpuEmpty = state.getCpuCardCount() == 0;

        // Fim por falta de cartas (diferencia perda normal vs empate na última carta)
        if (playerEmpty || cpuEmpty) {
            FinishReason reason = (lastRoundResult == RoundResult.DRAW)
                    ? FinishReason.TIE_ON_LAST_CARD
                    : FinishReason.CARDS_DEPLETED;
            if (playerEmpty && cpuEmpty) {
                state.finish(null, reason);
            } else if (playerEmpty) {
                state.finish(TurnOwner.CPU, reason);
            } else {
                state.finish(TurnOwner.PLAYER, reason);
            }
            return;
        }

        // Fim por limite de rodadas (maxRounds): vence quem tiver mais cartas na mão (monte de empate não conta)
        if (state.getRoundCount() >= state.getMaxRounds()) {
            int playerCount = state.getPlayerCardCount();
            int cpuCount = state.getCpuCardCount();
            if (playerCount > cpuCount) {
                state.finish(TurnOwner.PLAYER, FinishReason.MAX_ROUNDS_REACHED);
            } else if (cpuCount > playerCount) {
                state.finish(TurnOwner.CPU, FinishReason.MAX_ROUNDS_REACHED);
            } else {
                state.finish(null, FinishReason.MAX_ROUNDS_REACHED);
            }
        }
    }

    private record ComparisonOutcome(RoundResult result, boolean decidedBySuperTrump) {
    }
}
