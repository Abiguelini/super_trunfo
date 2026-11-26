package com.ecosupertrunfo.service;

import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.GameState;
import com.ecosupertrunfo.domain.GameStatus;
import com.ecosupertrunfo.domain.RoundOutcome;
import com.ecosupertrunfo.domain.RoundResult;
import com.ecosupertrunfo.domain.TurnOwner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static com.ecosupertrunfo.service.TestDeckBuilder.LENGTH_ID;
import static com.ecosupertrunfo.service.TestDeckBuilder.LIFESPAN_ID;
import static com.ecosupertrunfo.service.TestDeckBuilder.OFFSPRING_ID;
import static com.ecosupertrunfo.service.TestDeckBuilder.THREAT_ID;
import static com.ecosupertrunfo.service.TestDeckBuilder.WEIGHT_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitários puros do motor do jogo (JUnit 5, sem banco e determinísticos com Random/seed).
 */
class GameEngineTest {

    private GameEngine engine;
    private TestDeckBuilder builder;

    @BeforeEach
    void setUp() {
        engine = new GameEngine();
        builder = new TestDeckBuilder();
    }

    @Test
    void shouldDeal16CardsToEachPlayerWithoutDuplicatesAndDeterministicallyWithSeed() {
        List<Card> deck = builder.build32CardDeck();

        GameState state1 = engine.startGame(deck, "A", new Random(42L));
        GameState state2 = engine.startGame(deck, "A", new Random(42L));

        assertThat(state1.getPlayerCardCount()).isEqualTo(16);
        assertThat(state1.getCpuCardCount()).isEqualTo(16);
        assertThat(state1.getTiePileSize()).isZero();
        assertThat(state1.getCurrentTurn()).isEqualTo(TurnOwner.PLAYER);
        assertThat(state1.getStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(state1.getMaxRounds()).isEqualTo(GameEngine.DEFAULT_MAX_ROUNDS);

        // Nenhuma carta repetida entre as duas mãos
        Set<String> allCodes = new HashSet<>();
        state1.getPlayerCards().forEach(c -> allCodes.add(c.getCode()));
        state1.getCpuCards().forEach(c -> allCodes.add(c.getCode()));
        assertThat(allCodes).hasSize(32);

        // Mesma seed garante exatamente a mesma ordem de distribuição
        assertThat(state1.getPlayerCards()).extracting(Card::getCode)
                .containsExactlyElementsOf(state2.getPlayerCards().stream().map(Card::getCode).toList());
        assertThat(state1.getCpuCards()).extracting(Card::getCode)
                .containsExactlyElementsOf(state2.getCpuCards().stream().map(Card::getCode).toList());
    }

    @Test
    void shouldWinWithHigherValueWhenHigherWinsIsTrue() {
        Card p1 = builder.card("B1", "B", false, "700.0000", "350.0000", "55.0000", "1.0000", "2.0000");
        Card p2 = builder.card("B2", "B", false, "300.0000", "225.0000", "40.0000", "1.0000", "1.0000");
        Card c1 = builder.card("C1", "C", false, "72.5000", "92.0000", "55.0000", "125.0000", "2.0000");
        Card c2 = builder.card("C2", "C", false, "400.0000", "160.0000", "30.0000", "90.0000", "3.0000");

        GameState state = builder.state(List.of(p1, p2), List.of(c1, c2), TurnOwner.PLAYER, 50, "A");

        RoundOutcome outcome = engine.playPlayerTurn(state, WEIGHT_ID);

        assertThat(outcome.result()).isEqualTo(RoundResult.PLAYER_WIN);
        assertThat(outcome.decidedBySuperTrump()).isFalse();
        assertThat(outcome.winnerCard().getCode()).isEqualTo("B1");
        assertThat(outcome.playerCardsRemaining()).isEqualTo(3);
        assertThat(outcome.cpuCardsRemaining()).isEqualTo(1);
        assertThat(outcome.nextTurn()).isEqualTo(TurnOwner.PLAYER);
    }

    @Test
    void shouldWinWithLowerValueWhenHigherWinsIsFalse() {
        // Filhotes por ninhada (OFFSPRING_ID): higherWins=false -> 1.0000 vence 3.5000
        Card p1 = builder.card("A8", "A", false, "225.0000", "205.0000", "27.5000", "1.0000", "1.0000");
        Card p2 = builder.card("A7", "A", false, "125.0000", "190.0000", "12.5000", "1.0000", "1.0000");
        Card c1 = builder.card("D7", "D", false, "1.2500", "75.0000", "15.0000", "3.5000", "2.0000");
        Card c2 = builder.card("D8", "D", false, "1.0750", "72.5000", "38.3000", "2.5000", "2.0000");

        GameState state = builder.state(List.of(p1, p2), List.of(c1, c2), TurnOwner.PLAYER, 50, "A");

        RoundOutcome outcome = engine.playPlayerTurn(state, OFFSPRING_ID);

        assertThat(outcome.result()).isEqualTo(RoundResult.PLAYER_WIN);
        assertThat(outcome.playerValue()).isEqualByComparingTo("1.0000");
        assertThat(outcome.cpuValue()).isEqualByComparingTo("3.5000");
        assertThat(outcome.winnerCard().getCode()).isEqualTo("A8");
    }

    @Test
    void shouldTreatDifferentBigDecimalScalesAsTie() {
        Card p1 = builder.card("A1", "A", false, "10.0", "100", "10", "1.0", "1");
        Card p2 = builder.card("A2", "A", false, "20.0", "100", "10", "2.0", "1");
        Card c1 = builder.card("B1", "B", false, "10.0000", "100", "10", "1.0000", "1");
        Card c2 = builder.card("B2", "B", false, "5.0000", "100", "10", "3.0000", "1");

        GameState state = builder.state(List.of(p1, p2), List.of(c1, c2), TurnOwner.PLAYER, 50, "A");

        RoundOutcome tie = engine.playPlayerTurn(state, OFFSPRING_ID);

        assertThat(tie.result()).isEqualTo(RoundResult.DRAW);
        assertThat(tie.winnerCard()).isNull();
        assertThat(tie.tiePileSizeAfter()).isEqualTo(2);
    }

    @Test
    void shouldAccumulateTiePileKeepTurnOwnerAndAppendWonCardsInExactOrder() {
        // Rodada 1: empate (A1 vs B1) -> tiePile = [A1, B1], turno continua com PLAYER
        // Rodada 2: empate (A2 vs B2) -> tiePile = [A1, B1, A2, B2], turno continua com PLAYER
        // Rodada 3: PLAYER vence (A3 vs B3) -> recebe no fim da pilha:
        //           1) tiePile na ordem de entrada [A1, B1, A2, B2]
        //           2) própria carta jogada [A3]
        //           3) carta do adversário [B3]
        Card a1 = builder.card("A1", "A", false, "50.0000", "100", "10", "2.0000", "1");
        Card a2 = builder.card("A2", "A", false, "60.0000", "100", "10", "2.0000", "1");
        Card a3 = builder.card("A3", "A", false, "90.0000", "100", "10", "2.0000", "1");
        Card a4 = builder.card("A4", "A", false, "10.0000", "100", "10", "2.0000", "1");

        Card b1 = builder.card("B1", "B", false, "50.0000", "100", "10", "2.0000", "1");
        Card b2 = builder.card("B2", "B", false, "60.0000", "100", "10", "2.0000", "1");
        Card b3 = builder.card("B3", "B", false, "30.0000", "100", "10", "2.0000", "1");
        Card b4 = builder.card("B4", "B", false, "10.0000", "100", "10", "2.0000", "1");

        GameState state = builder.state(List.of(a1, a2, a3, a4), List.of(b1, b2, b3, b4), TurnOwner.PLAYER, 50, "A");

        RoundOutcome r1 = engine.playPlayerTurn(state, WEIGHT_ID);
        assertThat(r1.result()).isEqualTo(RoundResult.DRAW);
        assertThat(r1.tiePileSizeAfter()).isEqualTo(2);
        assertThat(r1.nextTurn()).isEqualTo(TurnOwner.PLAYER);

        RoundOutcome r2 = engine.playPlayerTurn(state, WEIGHT_ID);
        assertThat(r2.result()).isEqualTo(RoundResult.DRAW);
        assertThat(r2.tiePileSizeAfter()).isEqualTo(4);
        assertThat(r2.nextTurn()).isEqualTo(TurnOwner.PLAYER);

        RoundOutcome r3 = engine.playPlayerTurn(state, WEIGHT_ID);
        assertThat(r3.result()).isEqualTo(RoundResult.PLAYER_WIN);
        assertThat(r3.tiePileSizeAfter()).isZero();
        assertThat(r3.playerCardsRemaining()).isEqualTo(7);
        assertThat(r3.cpuCardsRemaining()).isEqualTo(1);

        // Verifica a ordem exata na mão do vencedor: A4 (restante) + tiePile (A1, B1, A2, B2) + própria (A3) + adversário (B3)
        assertThat(state.getPlayerCards()).extracting(Card::getCode)
                .containsExactly("A4", "A1", "B1", "A2", "B2", "A3", "B3");
    }

    @Test
    void shouldAppendWonCardsInExactOrderWhenCpuWinsAfterTie() {
        Card a1 = builder.card("A1", "A", false, "50.0000", "100", "10", "2.0000", "1");
        Card a2 = builder.card("A2", "A", false, "20.0000", "100", "10", "2.0000", "1");
        Card a3 = builder.card("A3", "A", false, "10.0000", "100", "10", "2.0000", "1");

        Card b1 = builder.card("B1", "B", false, "50.0000", "100", "10", "2.0000", "1");
        Card b2 = builder.card("B2", "B", false, "80.0000", "100", "10", "2.0000", "1");
        Card b3 = builder.card("B3", "B", false, "10.0000", "100", "10", "2.0000", "1");

        GameState state = builder.state(List.of(a1, a2, a3), List.of(b1, b2, b3), TurnOwner.CPU, 50, "A");

        engine.playRound(state, TurnOwner.CPU, WEIGHT_ID); // Empate: tiePile = [A1, B1]
        RoundOutcome r2 = engine.playRound(state, TurnOwner.CPU, WEIGHT_ID); // CPU vence (B2 > A2)

        assertThat(r2.result()).isEqualTo(RoundResult.CPU_WIN);
        // Ordem exata na mão do CPU: B3 (restante) + tiePile (A1, B1) + própria (B2) + adversário (A2)
        assertThat(state.getCpuCards()).extracting(Card::getCode)
                .containsExactly("B3", "A1", "B1", "B2", "A2");
    }

    @Test
    void shouldLoseGameWhenPlayerTiesWithLastCard() {
        Card pLast = builder.card("A1", "A", false, "50.0000", "100", "10", "2.0000", "1");
        Card c1 = builder.card("B1", "B", false, "50.0000", "100", "10", "2.0000", "1");
        Card c2 = builder.card("B2", "B", false, "80.0000", "100", "10", "2.0000", "1");

        GameState state = builder.state(List.of(pLast), List.of(c1, c2), TurnOwner.PLAYER, 50, "A");

        RoundOutcome outcome = engine.playPlayerTurn(state, WEIGHT_ID);

        assertThat(outcome.result()).isEqualTo(RoundResult.DRAW);
        assertThat(outcome.playerCardsRemaining()).isZero();
        assertThat(outcome.cpuCardsRemaining()).isEqualTo(1);
        assertThat(outcome.gameStatusAfter()).isEqualTo(GameStatus.FINISHED);
        assertThat(outcome.gameWinnerAfter()).isEqualTo(TurnOwner.CPU);
    }

    @Test
    void shouldLoseGameWhenCpuTiesWithLastCard() {
        Card p1 = builder.card("A1", "A", false, "50.0000", "100", "10", "2.0000", "1");
        Card p2 = builder.card("A2", "A", false, "80.0000", "100", "10", "2.0000", "1");
        Card cLast = builder.card("B1", "B", false, "50.0000", "100", "10", "2.0000", "1");

        GameState state = builder.state(List.of(p1, p2), List.of(cLast), TurnOwner.PLAYER, 50, "A");

        RoundOutcome outcome = engine.playPlayerTurn(state, WEIGHT_ID);

        assertThat(outcome.result()).isEqualTo(RoundResult.DRAW);
        assertThat(outcome.cpuCardsRemaining()).isZero();
        assertThat(outcome.gameStatusAfter()).isEqualTo(GameStatus.FINISHED);
        assertThat(outcome.gameWinnerAfter()).isEqualTo(TurnOwner.PLAYER);
    }

    @Test
    void shouldLoseSuperTrumpAgainstGroupAAndWinAgainstGroupsBAndCAndD() {
        // Super Trunfo (D1) tem peso minúsculo (0.3480), mas ameaça alta (3)
        Card superTrump = builder.card("D1", "D", true, "0.3480", "56", "27", "2.5000", "3");
        Card fillerP = builder.card("C8", "C", false, "1.0000", "125", "15", "17.5000", "2");
        Card fillerC = builder.card("C7", "C", false, "0.0080", "13.5", "3.5", "4.0000", "3");

        // 1) Contra Grupo A (mesmo D1 tendo ameaça maior: 3 > 1) -> Super Trunfo PERDE
        Card groupA = builder.card("A1", "A", false, "83.0000", "148.5", "12", "1.4300", "1");
        GameState vsA = builder.state(List.of(superTrump, fillerP), List.of(groupA, fillerC), TurnOwner.PLAYER, 50, "A");
        RoundOutcome outA = engine.playPlayerTurn(vsA, THREAT_ID);
        assertThat(outA.result()).isEqualTo(RoundResult.CPU_WIN);
        assertThat(outA.decidedBySuperTrump()).isTrue();
        assertThat(outA.winnerCard().getCode()).isEqualTo("A1");

        // 2) Contra Grupo B (mesmo D1 tendo peso muito menor: 0.3480 < 125000) -> Super Trunfo GANHA
        Card groupB = builder.card("B8", "B", false, "125000.0000", "2700", "85", "1.0000", "3");
        GameState vsB = builder.state(List.of(superTrump, fillerP), List.of(groupB, fillerC), TurnOwner.PLAYER, 50, "A");
        RoundOutcome outB = engine.playPlayerTurn(vsB, WEIGHT_ID);
        assertThat(outB.result()).isEqualTo(RoundResult.PLAYER_WIN);
        assertThat(outB.decidedBySuperTrump()).isTrue();
        assertThat(outB.winnerCard().getCode()).isEqualTo("D1");

        // 3) Contra Grupo C -> Super Trunfo GANHA
        Card groupC = builder.card("C2", "C", false, "400.0000", "160", "30", "90.0000", "3");
        GameState vsC = builder.state(List.of(superTrump, fillerP), List.of(groupC, fillerC), TurnOwner.PLAYER, 50, "A");
        RoundOutcome outC = engine.playPlayerTurn(vsC, WEIGHT_ID);
        assertThat(outC.result()).isEqualTo(RoundResult.PLAYER_WIN);
        assertThat(outC.decidedBySuperTrump()).isTrue();

        // 4) Contra Grupo D (mesmo D1 tendo peso menor) -> Super Trunfo GANHA
        Card groupD = builder.card("D6", "D", false, "10.0000", "121", "50", "1.0000", "3");
        GameState vsD = builder.state(List.of(superTrump, fillerP), List.of(groupD, fillerC), TurnOwner.PLAYER, 50, "A");
        RoundOutcome outD = engine.playPlayerTurn(vsD, WEIGHT_ID);
        assertThat(outD.result()).isEqualTo(RoundResult.PLAYER_WIN);
        assertThat(outD.decidedBySuperTrump()).isTrue();
    }

    @Test
    void shouldRespectConfigurableSuperTrumpDefeatedByGroup() {
        Card superTrump = builder.card("D1", "D", true, "0.3480", "56", "27", "2.5000", "3");
        Card groupA = builder.card("A1", "A", false, "83.0000", "148.5", "12", "1.4300", "1");
        Card groupB = builder.card("B1", "B", false, "700.0000", "350", "55", "1.0000", "2");
        Card filler = builder.card("C1", "C", false, "72.5000", "92", "55", "125.0000", "2");

        // Se configurarmos o grupo vencedor do Super Trunfo como "B": A perde e B vence
        GameState vsA = builder.state(List.of(superTrump, filler), List.of(groupA, filler), TurnOwner.PLAYER, 50, "B");
        assertThat(engine.playPlayerTurn(vsA, WEIGHT_ID).result()).isEqualTo(RoundResult.PLAYER_WIN);

        GameState vsB = builder.state(List.of(superTrump, filler), List.of(groupB, filler), TurnOwner.PLAYER, 50, "B");
        assertThat(engine.playPlayerTurn(vsB, WEIGHT_ID).result()).isEqualTo(RoundResult.CPU_WIN);
    }

    @Test
    void shouldFinishGameWhenOpponentRunsOutOfCardsAndPassTurnToWinner() {
        Card p1 = builder.card("B1", "B", false, "10.0000", "100", "10", "1.0000", "1");
        Card p2 = builder.card("B2", "B", false, "90.0000", "100", "10", "1.0000", "1");
        Card c1 = builder.card("C1", "C", false, "50.0000", "100", "10", "1.0000", "1");

        GameState state = builder.state(List.of(p1, p2), List.of(c1), TurnOwner.PLAYER, 50, "A");

        // Rodada 1: CPU vence e passa a ter a vez
        RoundOutcome r1 = engine.playPlayerTurn(state, WEIGHT_ID);
        assertThat(r1.result()).isEqualTo(RoundResult.CPU_WIN);
        assertThat(r1.nextTurn()).isEqualTo(TurnOwner.CPU);
        assertThat(r1.gameStatusAfter()).isEqualTo(GameStatus.IN_PROGRESS);

        // Rodada 2: CPU joga WEIGHT_ID, mas p2 (90) > c1 (50) -> PLAYER vence; agora c1 é substituído por p1 no topo do CPU
        RoundOutcome r2 = engine.playRound(state, TurnOwner.CPU, WEIGHT_ID);
        assertThat(r2.result()).isEqualTo(RoundResult.PLAYER_WIN);
        assertThat(r2.nextTurn()).isEqualTo(TurnOwner.PLAYER);

        // Rodada 3: PLAYER joga p2 (90) vs p1 (10) -> CPU fica sem cartas e partida termina
        RoundOutcome r3 = engine.playPlayerTurn(state, WEIGHT_ID);
        assertThat(r3.result()).isEqualTo(RoundResult.PLAYER_WIN);
        assertThat(r3.cpuCardsRemaining()).isZero();
        assertThat(r3.gameStatusAfter()).isEqualTo(GameStatus.FINISHED);
        assertThat(r3.gameWinnerAfter()).isEqualTo(TurnOwner.PLAYER);
    }

    @Test
    void shouldFinishGameAtMaxRoundsWithMostCardsInHandOrDrawWhenEqual() {
        // Caso 1: atinge maxRounds=1 com PLAYER tendo mais cartas na mão (3 vs 1) -> PLAYER vence
        Card p1 = builder.card("A1", "A", false, "100", "100", "10", "1", "1");
        Card p2 = builder.card("A2", "A", false, "50", "100", "10", "1", "1");
        Card c1 = builder.card("B1", "B", false, "20", "100", "10", "1", "1");
        Card c2 = builder.card("B2", "B", false, "50", "100", "10", "1", "1");

        GameState statePlayerAhead = builder.state(List.of(p1, p2), List.of(c1, c2), TurnOwner.PLAYER, 1, "A");
        RoundOutcome outPlayer = engine.playPlayerTurn(statePlayerAhead, WEIGHT_ID);
        assertThat(outPlayer.gameStatusAfter()).isEqualTo(GameStatus.FINISHED);
        assertThat(outPlayer.gameWinnerAfter()).isEqualTo(TurnOwner.PLAYER);

        // Caso 2: atinge maxRounds=1 em empate (1 carta na mão de cada + 2 no monte de empate) -> winner = null
        GameState stateTieAtLimit = builder.state(List.of(p2, p1), List.of(c2, c1), TurnOwner.PLAYER, 1, "A");
        RoundOutcome outDraw = engine.playPlayerTurn(stateTieAtLimit, WEIGHT_ID);
        assertThat(outDraw.result()).isEqualTo(RoundResult.DRAW);
        assertThat(outDraw.tiePileSizeAfter()).isEqualTo(2);
        assertThat(outDraw.playerCardsRemaining()).isEqualTo(1);
        assertThat(outDraw.cpuCardsRemaining()).isEqualTo(1);
        assertThat(outDraw.gameStatusAfter()).isEqualTo(GameStatus.FINISHED);
        assertThat(outDraw.gameWinnerAfter()).isNull();
    }

    @Test
    void shouldValidateInvalidAttributeFinishedGameAndWrongTurn() {
        Card p1 = builder.card("A1", "A", false, "100", "100", "10", "1", "1");
        Card c1 = builder.card("B1", "B", false, "20", "100", "10", "1", "1");

        GameState state = builder.state(List.of(p1), List.of(c1), TurnOwner.PLAYER, 50, "A");

        // Atributo fora do baralho
        assertThatThrownBy(() -> engine.playPlayerTurn(state, 999L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("999");

        // Turno errado (é vez de PLAYER, mas CPU tenta jogar)
        assertThatThrownBy(() -> engine.playRound(state, TurnOwner.CPU, WEIGHT_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("CPU");

        // Encerra a partida jogando a única carta
        RoundOutcome finalRound = engine.playPlayerTurn(state, WEIGHT_ID);
        assertThat(finalRound.gameStatusAfter()).isEqualTo(GameStatus.FINISHED);

        // Jogar novamente em partida encerrada deve falhar
        assertThatThrownBy(() -> engine.playPlayerTurn(state, WEIGHT_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("encerrada");
    }

    @Test
    void shouldPreserveCardCountAndNoDuplicatesAcross250FullSimulatedMatches() {
        List<Card> deck = builder.build32CardDeck();

        // 1) 250 partidas com limite padrão (50 rodadas): valida invariantes sob limite padrão
        int naturalWithDefaultLimit = simulateMatchesAndVerifyInvariants(deck, 250, GameEngine.DEFAULT_MAX_ROUNDS);
        assertThat(naturalWithDefaultLimit).isGreaterThan(0);

        // 2) 250 partidas com limite alto (500 rodadas): garante cobertura forte de fim natural (0 cartas)
        int naturalWithHighLimit = simulateMatchesAndVerifyInvariants(deck, 250, 500);
        assertThat(naturalWithHighLimit)
                .as("Com limite alto (500 rodadas), a grande maioria das 250 partidas deve terminar naturalmente por falta de cartas")
                .isGreaterThanOrEqualTo(200);
    }

    private int simulateMatchesAndVerifyInvariants(List<Card> deck, int matches, int maxRounds) {
        int naturalEndings = 0;

        for (long seed = 1L; seed <= matches; seed++) {
            Random matchRandom = new Random(seed);
            CpuAttributeSelector randomSelector = new RandomCpuSelector(new Random(seed * 31L));
            GameState state = engine.startGame(deck, "A", maxRounds, matchRandom);

            while (state.getStatus() == GameStatus.IN_PROGRESS) {
                TurnOwner turn = state.getCurrentTurn();
                Card activeCard = (turn == TurnOwner.PLAYER) ? state.peekPlayerCard() : state.peekCpuCard();
                Long chosenAttributeId = randomSelector.chooseAttribute(activeCard, deck).getId();

                engine.playRound(state, turn, chosenAttributeId);

                // Invariante 1: jogador + CPU + monte de empate = sempre 32 cartas
                int total = state.getPlayerCardCount() + state.getCpuCardCount() + state.getTiePileSize();
                assertThat(total)
                        .as("Seed %d rodada %d deve manter 32 cartas no total", seed, state.getRoundCount())
                        .isEqualTo(32);

                // Invariante 2: zero cartas duplicadas ou perdidas
                Set<String> uniqueCodes = new HashSet<>();
                state.getPlayerCards().forEach(c -> uniqueCodes.add(c.getCode()));
                state.getCpuCards().forEach(c -> uniqueCodes.add(c.getCode()));
                state.getTiePile().forEach(c -> uniqueCodes.add(c.getCode()));
                assertThat(uniqueCodes)
                        .as("Seed %d rodada %d não pode conter duplicatas", seed, state.getRoundCount())
                        .hasSize(32);

                assertThat(state.getRoundCount()).isLessThanOrEqualTo(maxRounds);
            }

            // Invariante 3: toda partida termina como FINISHED
            assertThat(state.getStatus()).isEqualTo(GameStatus.FINISHED);

            if (state.getPlayerCardCount() == 0 || state.getCpuCardCount() == 0) {
                naturalEndings++;
            }
        }

        return naturalEndings;
    }
}
