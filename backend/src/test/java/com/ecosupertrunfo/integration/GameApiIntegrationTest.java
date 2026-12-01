package com.ecosupertrunfo.integration;

import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.CardPileType;
import com.ecosupertrunfo.domain.CpuDifficulty;
import com.ecosupertrunfo.domain.Deck;
import com.ecosupertrunfo.domain.FinishReason;
import com.ecosupertrunfo.domain.Game;
import com.ecosupertrunfo.domain.GameCardPile;
import com.ecosupertrunfo.domain.Player;
import com.ecosupertrunfo.repository.CardRepository;
import com.ecosupertrunfo.repository.DeckRepository;
import com.ecosupertrunfo.repository.GameCardPileRepository;
import com.ecosupertrunfo.repository.GameRepository;
import com.ecosupertrunfo.repository.PlayerRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integração end-to-end da API de partidas (Fase 4) com servidor HTTP real
 * e PostgreSQL 16 via Testcontainers.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GameApiIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private DeckRepository deckRepository;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private GameCardPileRepository gameCardPileRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateAnonymousGameAndNeverExposeCpuHandOnGet() throws Exception {
        Long deckId = getSeedDeckId();

        ResponseEntity<String> createResp = postJson("/api/games", Map.of(
                "deckId", deckId,
                "playerNickname", "   "
        ));

        assertThat(createResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        JsonNode created = objectMapper.readTree(createResp.getBody());
        long gameId = created.get("gameId").asLong();

        assertThat(created.get("playerNickname").asText()).isEqualTo("Anônimo");
        assertThat(created.get("status").asText()).isEqualTo("IN_PROGRESS");
        assertThat(created.get("currentTurn").asText()).isEqualTo("PLAYER");
        assertThat(created.get("playerCardCount").asInt()).isEqualTo(16);
        assertThat(created.get("cpuCardCount").asInt()).isEqualTo(16);
        assertThat(created.get("tiePileSize").asInt()).isZero();
        assertThat(created.get("playerTopCard").get("attributes")).hasSize(5);

        // GET /api/games/{id} não pode vazar a mão nem a carta do topo do computador
        ResponseEntity<String> getResp = restTemplate.getForEntity("/api/games/" + gameId, String.class);
        assertThat(getResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        String rawJson = getResp.getBody();
        assertThat(rawJson).doesNotContain("cpuCard\"");
        assertThat(rawJson).doesNotContain("cpuTopCard");
        assertThat(rawJson).doesNotContain("cpuCards");
    }

    @Test
    void shouldTrimNicknameAndValidateCreateGamePayloadWithProblemDetail400() throws Exception {
        Long deckId = getSeedDeckId();

        // Trim no apelido
        ResponseEntity<String> okResp = postJson("/api/games", Map.of(
                "deckId", deckId,
                "playerNickname", "  Alvaro  ",
                "maxRounds", 20
        ));
        assertThat(okResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        JsonNode created = objectMapper.readTree(okResp.getBody());
        assertThat(created.get("playerNickname").asText()).isEqualTo("Alvaro");
        assertThat(created.get("maxRounds").asInt()).isEqualTo(20);

        // maxRounds < 10 -> 400 ProblemDetail
        ResponseEntity<String> lowResp = postJson("/api/games", Map.of("deckId", deckId, "maxRounds", 9));
        assertThat(lowResp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(lowResp.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).isTrue();
        assertThat(objectMapper.readTree(lowResp.getBody()).get("errors").has("maxRounds")).isTrue();

        // maxRounds > 200 -> 400 ProblemDetail
        ResponseEntity<String> highResp = postJson("/api/games", Map.of("deckId", deckId, "maxRounds", 201));
        assertThat(highResp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(highResp.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).isTrue();

        // Apelido > 60 caracteres -> 400 ProblemDetail
        ResponseEntity<String> longNickResp = postJson("/api/games", Map.of(
                "deckId", deckId,
                "playerNickname", "A".repeat(61)
        ));
        assertThat(longNickResp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(objectMapper.readTree(longNickResp.getBody()).get("errors").has("playerNickname")).isTrue();
    }

    @Test
    void shouldPlayFullMatchViaApiKeeping32CardsInvariantAndValidHistory() throws Exception {
        Long deckId = getSeedDeckId();

        ResponseEntity<String> createResp = postJson("/api/games", Map.of(
                "deckId", deckId,
                "playerNickname", "Residente",
                "maxRounds", 30
        ));
        assertThat(createResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        JsonNode state = objectMapper.readTree(createResp.getBody());
        long gameId = state.get("gameId").asLong();

        int roundNumber = 0;
        boolean sawCpuTurn = false;

        while ("IN_PROGRESS".equals(state.get("status").asText())) {
            roundNumber++;
            String turn = state.get("currentTurn").asText();
            ResponseEntity<String> roundResp;

            if ("PLAYER".equals(turn)) {
                // Alterna entre os 5 atributos da carta do topo do jogador
                JsonNode attrs = state.get("playerTopCard").get("attributes");
                long chosenAttrId = attrs.get((roundNumber - 1) % attrs.size()).get("attributeId").asLong();
                roundResp = postJson("/api/games/" + gameId + "/rounds", Map.of(
                        "attributeId", chosenAttrId,
                        "expectedRoundNumber", roundNumber
                ));
            } else {
                sawCpuTurn = true;
                // Na vez do CPU, envia sem attributeId
                roundResp = postJson("/api/games/" + gameId + "/rounds", Map.of(
                        "expectedRoundNumber", roundNumber
                ));
            }

            assertThat(roundResp.getStatusCode()).isEqualTo(HttpStatus.OK);
            JsonNode roundJson = objectMapper.readTree(roundResp.getBody());
            state = roundJson.get("gameState");

            // Invariante: soma das cartas sempre igual a 32
            int totalCards = state.get("playerCardCount").asInt()
                    + state.get("cpuCardCount").asInt()
                    + state.get("tiePileSize").asInt();
            assertThat(totalCards)
                    .as("Soma das cartas na rodada %d deve ser sempre 32", roundNumber)
                    .isEqualTo(32);

            // Regra do "Você sabia?": presente quando há vencedor; null em caso de empate
            String result = roundJson.get("result").asText();
            if ("DRAW".equals(result)) {
                assertThat(roundJson.get("winnerFunFact").isNull()).isTrue();
                assertThat(roundJson.get("winnerFunFactSource").isNull()).isTrue();
            } else {
                assertThat(roundJson.get("winnerFunFact").asText()).isNotBlank();
                assertThat(roundJson.get("winnerFunFactSource").asText()).contains("https://");
            }

            // Garante que @Version incrementa em toda rodada (inclusive empates)
            Game persistedGame = gameRepository.findById(gameId).orElseThrow();
            assertThat(persistedGame.getVersion()).isEqualTo(roundNumber);
        }

        // Partida finalizada com motivo válido
        assertThat(state.get("status").asText()).isEqualTo("FINISHED");
        assertThat(state.get("finishReason").asText())
                .isIn("CARDS_DEPLETED", "TIE_ON_LAST_CARD", "MAX_ROUNDS_REACHED");

        // Confere histórico completo e estatísticas
        ResponseEntity<String> historyResp = restTemplate.getForEntity("/api/games/" + gameId + "/history", String.class);
        assertThat(historyResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode history = objectMapper.readTree(historyResp.getBody());
        assertThat(history.get("totalRounds").asInt()).isEqualTo(roundNumber);
        assertThat(history.get("rounds")).hasSize(roundNumber);
        long statsSum = history.get("playerWins").asLong()
                + history.get("cpuWins").asLong()
                + history.get("draws").asLong();
        assertThat(statsSum).isEqualTo(roundNumber);

        // Tentar jogar em partida já finalizada -> 409 Conflict ProblemDetail
        ResponseEntity<String> afterFinishResp = postJson("/api/games/" + gameId + "/rounds", Map.of("attributeId", 1));
        assertThat(afterFinishResp.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(afterFinishResp.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).isTrue();

        assertThat(roundNumber).isGreaterThan(0);
        // Só informativo: em partidas de até 30 rodadas quase sempre há vez do CPU, mas não falhamos se jogador vencer todas
        assertThat(sawCpuTurn || "PLAYER".equals(state.get("winner").asText())).isTrue();
    }

    @Test
    void shouldReturnProblemDetail404ForMissingGameAnd400ForInvalidAttributeAnd409ForWrongTurn() throws Exception {
        // 404 partida inexistente
        ResponseEntity<String> notFound = restTemplate.getForEntity("/api/games/99999", String.class);
        assertThat(notFound.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(notFound.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).isTrue();

        Long deckId = getSeedDeckId();
        JsonNode created = objectMapper.readTree(postJson("/api/games", Map.of("deckId", deckId)).getBody());
        long gameId = created.get("gameId").asLong();

        // 400 atributo fora do baralho
        ResponseEntity<String> badAttr = postJson("/api/games/" + gameId + "/rounds", Map.of("attributeId", 99999));
        assertThat(badAttr.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(badAttr.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).isTrue();

        // 400 sem attributeId na vez do jogador
        ResponseEntity<String> missingAttr = postJson("/api/games/" + gameId + "/rounds", Map.of());
        assertThat(missingAttr.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(missingAttr.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).isTrue();

        // 409 expectedRoundNumber desatualizado (duplo clique sequencial)
        ResponseEntity<String> staleRound = postJson("/api/games/" + gameId + "/rounds", Map.of(
                "attributeId", 1,
                "expectedRoundNumber", 99
        ));
        assertThat(staleRound.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(staleRound.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).isTrue();

        // Joga até chegar na vez do CPU para validar 409 quando jogador tenta enviar attributeId na vez do CPU
        JsonNode state = created;
        int attempts = 0;
        while ("IN_PROGRESS".equals(state.get("status").asText())
                && "PLAYER".equals(state.get("currentTurn").asText())
                && attempts < 50) {
            attempts++;
            long attrId = state.get("playerTopCard").get("attributes").get(attempts % 5).get("attributeId").asLong();
            JsonNode round = objectMapper.readTree(
                    postJson("/api/games/" + gameId + "/rounds", Map.of("attributeId", attrId)).getBody());
            state = round.get("gameState");
        }

        if ("IN_PROGRESS".equals(state.get("status").asText()) && "CPU".equals(state.get("currentTurn").asText())) {
            ResponseEntity<String> wrongTurn = postJson("/api/games/" + gameId + "/rounds", Map.of("attributeId", 1));
            assertThat(wrongTurn.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertThat(wrongTurn.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).isTrue();
        }
    }

    @Test
    void shouldHandleTwoParallelRequestsForSameRoundWithOne200AndOne409() throws Exception {
        Long deckId = getSeedDeckId();
        JsonNode created = objectMapper.readTree(postJson("/api/games", Map.of("deckId", deckId)).getBody());
        long gameId = created.get("gameId").asLong();
        long firstAttrId = created.get("playerTopCard").get("attributes").get(0).get("attributeId").asLong();

        // CyclicBarrier sincroniza as duas threads para dispararem a mesma rodada ao mesmo tempo
        CyclicBarrier barrier = new CyclicBarrier(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                futures.add(executor.submit(() -> {
                    barrier.await();
                    ResponseEntity<String> resp = postJson("/api/games/" + gameId + "/rounds", Map.of(
                            "attributeId", firstAttrId,
                            "expectedRoundNumber", 1
                    ));
                    return resp.getStatusCode().value();
                }));
            }

            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> future : futures) {
                statuses.add(future.get());
            }

            // Exatamente uma requisição vence (200) e a concorrente recebe 409 Conflict
            assertThat(statuses).containsExactlyInAnyOrder(200, 409);

            // Apenas 1 rodada foi persistida e @Version incrementou exatamente uma vez
            Game persisted = gameRepository.findById(gameId).orElseThrow();
            assertThat(persisted.getRoundCount()).isEqualTo(1);
            assertThat(persisted.getVersion()).isEqualTo(1L);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldSupportEasyAndNormalDifficultyAndRejectInvalidDifficultyWith400() throws Exception {
        Long deckId = getSeedDeckId();

        // Padrão quando difficulty não é informado: NORMAL
        ResponseEntity<String> defaultResp = postJson("/api/games", Map.of("deckId", deckId));
        assertThat(defaultResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        JsonNode defaultGame = objectMapper.readTree(defaultResp.getBody());
        assertThat(defaultGame.get("difficulty").asText()).isEqualTo("NORMAL");
        assertThat(gameRepository.findById(defaultGame.get("gameId").asLong()).orElseThrow().getDifficulty())
                .isEqualTo(CpuDifficulty.NORMAL);

        // Criação explícita em modo EASY + persistência verificada no banco e no /history
        ResponseEntity<String> easyResp = postJson("/api/games", Map.of(
                "deckId", deckId,
                "playerNickname", "Explorador",
                "difficulty", "EASY",
                "maxRounds", 12
        ));
        assertThat(easyResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        JsonNode easyGame = objectMapper.readTree(easyResp.getBody());
        long easyGameId = easyGame.get("gameId").asLong();
        assertThat(easyGame.get("difficulty").asText()).isEqualTo("EASY");
        assertThat(gameRepository.findById(easyGameId).orElseThrow().getDifficulty())
                .isEqualTo(CpuDifficulty.EASY);

        // Joga até chegar na vez do CPU e confirma que o modo EASY (RandomCpuSelector) resolve a rodada normalmente
        JsonNode state = easyGame;
        int roundNum = 0;
        boolean playedCpuTurn = false;
        while ("IN_PROGRESS".equals(state.get("status").asText()) && roundNum < 12) {
            roundNum++;
            if ("PLAYER".equals(state.get("currentTurn").asText())) {
                long attrId = state.get("playerTopCard").get("attributes").get(0).get("attributeId").asLong();
                state = objectMapper.readTree(postJson("/api/games/" + easyGameId + "/rounds", Map.of(
                        "attributeId", attrId,
                        "expectedRoundNumber", roundNum
                )).getBody()).get("gameState");
            } else {
                ResponseEntity<String> cpuResp = postJson("/api/games/" + easyGameId + "/rounds", Map.of(
                        "expectedRoundNumber", roundNum
                ));
                assertThat(cpuResp.getStatusCode()).isEqualTo(HttpStatus.OK);
                state = objectMapper.readTree(cpuResp.getBody()).get("gameState");
                playedCpuTurn = true;
                break;
            }
        }
        assertThat(playedCpuTurn || "FINISHED".equals(state.get("status").asText())).isTrue();

        JsonNode history = objectMapper.readTree(
                restTemplate.getForEntity("/api/games/" + easyGameId + "/history", String.class).getBody());
        assertThat(history.get("difficulty").asText()).isEqualTo("EASY");

        // Valor inválido para difficulty -> 400 ProblemDetail
        ResponseEntity<String> invalidResp = postJson("/api/games", Map.of(
                "deckId", deckId,
                "difficulty", "HARD"
        ));
        assertThat(invalidResp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(invalidResp.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).isTrue();
    }

    @Test
    void shouldForceAndPersistAllThreeFinishReasonsInPostgres() throws Exception {
        Deck deck = deckRepository.findAllByOrderByIdAsc().stream().findFirst().orElseThrow();
        List<Card> deckCards = cardRepository.findAllByDeckIdWithAttributesOrderByCode(deck.getId());

        // --- 1) CARDS_DEPLETED: jogador (B8 Baleia-azul, 125.000 kg) vence a única carta do CPU (C7, 0.008 kg) ---
        Card heaviestCard = deckCards.stream().filter(c -> "B8".equals(c.getCode())).findFirst().orElseThrow();
        Card lightestCard = deckCards.stream().filter(c -> "C7".equals(c.getCode())).findFirst().orElseThrow();
        Long weightAttrId = heaviestCard.getAttributeValues().stream()
                .filter(av -> "average_weight_kg".equals(av.getAttribute().getCode()))
                .findFirst().orElseThrow().getAttribute().getId();

        List<Card> player31 = new ArrayList<>();
        player31.add(heaviestCard);
        for (Card c : deckCards) {
            if (!c.getId().equals(heaviestCard.getId()) && !c.getId().equals(lightestCard.getId())) {
                player31.add(c);
            }
        }
        Game depletedGame = persistDeterministicGame(deck, "TesteDepleted", 50, player31, List.of(lightestCard));

        ResponseEntity<String> depletedResp = postJson("/api/games/" + depletedGame.getId() + "/rounds", Map.of(
                "attributeId", weightAttrId,
                "expectedRoundNumber", 1
        ));
        assertThat(depletedResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode depletedState = objectMapper.readTree(depletedResp.getBody()).get("gameState");
        assertThat(depletedState.get("status").asText()).isEqualTo("FINISHED");
        assertThat(depletedState.get("winner").asText()).isEqualTo("PLAYER");
        assertThat(depletedState.get("finishReason").asText()).isEqualTo("CARDS_DEPLETED");
        assertThat(depletedState.get("playerCardCount").asInt()).isEqualTo(32);
        assertThat(depletedState.get("cpuCardCount").asInt()).isZero();
        assertThat(gameRepository.findById(depletedGame.getId()).orElseThrow().getFinishReason())
                .isEqualTo(FinishReason.CARDS_DEPLETED);

        // --- 2) TIE_ON_LAST_CARD: jogador com apenas 1 carta empata com o CPU no nível de ameaça e perde ---
        List<Card> crNonSuperTrump = deckCards.stream()
                .filter(c -> !c.isSuperTrump())
                .filter(c -> c.getAttributeValues().stream().anyMatch(av ->
                        "threat_level".equals(av.getAttribute().getCode())
                                && av.getNumericValue().compareTo(new BigDecimal("3")) == 0))
                .toList();
        assertThat(crNonSuperTrump.size()).isGreaterThanOrEqualTo(2);
        Card playerLastCard = crNonSuperTrump.get(0);
        Card cpuTopCard = crNonSuperTrump.get(1);
        Long threatAttrId = playerLastCard.getAttributeValues().stream()
                .filter(av -> "threat_level".equals(av.getAttribute().getCode()))
                .findFirst().orElseThrow().getAttribute().getId();

        List<Card> cpu31 = new ArrayList<>();
        cpu31.add(cpuTopCard);
        for (Card c : deckCards) {
            if (!c.getId().equals(playerLastCard.getId()) && !c.getId().equals(cpuTopCard.getId())) {
                cpu31.add(c);
            }
        }
        Game tieLastCardGame = persistDeterministicGame(deck, "TesteTieLastCard", 50, List.of(playerLastCard), cpu31);

        ResponseEntity<String> tieResp = postJson("/api/games/" + tieLastCardGame.getId() + "/rounds", Map.of(
                "attributeId", threatAttrId,
                "expectedRoundNumber", 1
        ));
        assertThat(tieResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode tieJson = objectMapper.readTree(tieResp.getBody());
        assertThat(tieJson.get("result").asText()).isEqualTo("DRAW");
        assertThat(tieJson.get("winnerFunFact").isNull()).isTrue();
        assertThat(tieJson.get("winnerFunFactSource").isNull()).isTrue();
        assertThat(tieJson.get("gameState").get("status").asText()).isEqualTo("FINISHED");
        assertThat(tieJson.get("gameState").get("winner").asText()).isEqualTo("CPU");
        assertThat(tieJson.get("gameState").get("finishReason").asText()).isEqualTo("TIE_ON_LAST_CARD");
        assertThat(gameRepository.findById(tieLastCardGame.getId()).orElseThrow().getFinishReason())
                .isEqualTo(FinishReason.TIE_ON_LAST_CARD);

        // --- 3) MAX_ROUNDS_REACHED: partida com maxRounds=10 (impossível zerar 16 cartas em 10 rodadas) ---
        JsonNode maxRoundsState = objectMapper.readTree(postJson("/api/games", Map.of(
                "deckId", deck.getId(),
                "playerNickname", "TesteMaxRounds",
                "maxRounds", 10
        )).getBody());
        long maxRoundsGameId = maxRoundsState.get("gameId").asLong();

        for (int r = 1; r <= 10; r++) {
            ResponseEntity<String> roundResp;
            if ("PLAYER".equals(maxRoundsState.get("currentTurn").asText())) {
                long attrId = maxRoundsState.get("playerTopCard").get("attributes").get(0).get("attributeId").asLong();
                roundResp = postJson("/api/games/" + maxRoundsGameId + "/rounds", Map.of(
                        "attributeId", attrId,
                        "expectedRoundNumber", r
                ));
            } else {
                roundResp = postJson("/api/games/" + maxRoundsGameId + "/rounds", Map.of(
                        "expectedRoundNumber", r
                ));
            }
            assertThat(roundResp.getStatusCode()).isEqualTo(HttpStatus.OK);
            maxRoundsState = objectMapper.readTree(roundResp.getBody()).get("gameState");
        }

        assertThat(maxRoundsState.get("status").asText()).isEqualTo("FINISHED");
        assertThat(maxRoundsState.get("finishReason").asText()).isEqualTo("MAX_ROUNDS_REACHED");
        assertThat(maxRoundsState.get("roundCount").asInt()).isEqualTo(10);
        assertThat(gameRepository.findById(maxRoundsGameId).orElseThrow().getFinishReason())
                .isEqualTo(FinishReason.MAX_ROUNDS_REACHED);

        JsonNode maxHistory = objectMapper.readTree(
                restTemplate.getForEntity("/api/games/" + maxRoundsGameId + "/history", String.class).getBody());
        assertThat(maxHistory.get("finishReason").asText()).isEqualTo("MAX_ROUNDS_REACHED");
        assertThat(maxHistory.get("totalRounds").asInt()).isEqualTo(10);
    }

    @Test
    void shouldAllowCorsPreflightOptionsFromLocalhostFrontend() {
        for (String origin : List.of("http://localhost:5173", "http://localhost:8081")) {
            HttpHeaders headers = new HttpHeaders();
            headers.setOrigin(origin);
            headers.setAccessControlRequestMethod(HttpMethod.POST);
            headers.setAccessControlRequestHeaders(List.of("Content-Type"));

            ResponseEntity<Void> response = restTemplate.exchange(
                    "/api/games",
                    HttpMethod.OPTIONS,
                    new HttpEntity<>(headers),
                    Void.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getHeaders().getAccessControlAllowOrigin()).isEqualTo(origin);
            assertThat(response.getHeaders().getAccessControlAllowMethods()).contains(HttpMethod.POST);
            assertThat(response.getHeaders().getAccessControlAllowHeaders()).contains("Content-Type");
        }
    }

    private Game persistDeterministicGame(Deck deck,
                                          String nickname,
                                          int maxRounds,
                                          List<Card> playerCards,
                                          List<Card> cpuCards) {
        Player player = playerRepository.save(new Player(nickname));
        Game game = gameRepository.save(
                new Game(deck, player, deck.getSuperTrumpDefeatedByGroup(), maxRounds, CpuDifficulty.NORMAL));

        List<GameCardPile> piles = new ArrayList<>(playerCards.size() + cpuCards.size());
        for (int i = 0; i < playerCards.size(); i++) {
            piles.add(new GameCardPile(game, playerCards.get(i), CardPileType.PLAYER, i));
        }
        for (int i = 0; i < cpuCards.size(); i++) {
            piles.add(new GameCardPile(game, cpuCards.get(i), CardPileType.CPU, i));
        }
        gameCardPileRepository.saveAll(piles);
        return game;
    }

    private ResponseEntity<String> postJson(String url, Object body) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String json = objectMapper.writeValueAsString(body);
        return restTemplate.postForEntity(url, new HttpEntity<>(json, headers), String.class);
    }

    private Long getSeedDeckId() {
        return deckRepository.findAllByOrderByIdAsc().stream()
                .findFirst()
                .map(Deck::getId)
                .orElseThrow();
    }
}
