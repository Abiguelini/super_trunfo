package com.ecosupertrunfo.integration;

import com.ecosupertrunfo.domain.Deck;
import com.ecosupertrunfo.domain.Game;
import com.ecosupertrunfo.repository.DeckRepository;
import com.ecosupertrunfo.repository.GameRepository;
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
    private GameRepository gameRepository;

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
    void shouldAllowCorsPreflightOptionsFromLocalhostFrontend() {
        HttpHeaders headers = new HttpHeaders();
        headers.setOrigin("http://localhost:5173");
        headers.setAccessControlRequestMethod(HttpMethod.POST);
        headers.setAccessControlRequestHeaders(List.of("Content-Type"));

        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/games",
                HttpMethod.OPTIONS,
                new HttpEntity<>(headers),
                Void.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getAccessControlAllowOrigin()).isEqualTo("http://localhost:5173");
        assertThat(response.getHeaders().getAccessControlAllowMethods()).contains(HttpMethod.POST);
        assertThat(response.getHeaders().getAccessControlAllowHeaders()).contains("Content-Type");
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
