package com.ecosupertrunfo.service;

import com.ecosupertrunfo.domain.Attribute;
import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.GameState;
import com.ecosupertrunfo.domain.RoundOutcome;
import com.ecosupertrunfo.domain.TurnOwner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static com.ecosupertrunfo.service.TestDeckBuilder.OFFSPRING_ID;
import static com.ecosupertrunfo.service.TestDeckBuilder.WEIGHT_ID;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários das estratégias de escolha de atributo do computador (sem banco).
 */
class CpuAttributeSelectorTest {

    private TestDeckBuilder builder;
    private RelativeBestCpuSelector relativeBestSelector;

    @BeforeEach
    void setUp() {
        builder = new TestDeckBuilder();
        relativeBestSelector = new RelativeBestCpuSelector();
    }

    @Test
    void relativeBestSelectorShouldPickStrongestAttributeForHigherWins() {
        List<Card> deck = List.of(
                builder.card("B8", "B", false, "125000.0000", "20.0000", "10.0000", "50.0000", "1.0000"),
                builder.card("A1", "A", false, "80.0000", "150.0000", "20.0000", "2.0000", "3.0000"),
                builder.card("A2", "A", false, "25.0000", "140.0000", "18.0000", "3.0000", "3.0000")
        );

        // Para B8, o único atributo em que vence todas as outras cartas é o peso (higherWins=true)
        Attribute chosen = relativeBestSelector.chooseAttribute(deck.getFirst(), deck);

        assertThat(chosen.getId()).isEqualTo(WEIGHT_ID);
    }

    @Test
    void relativeBestSelectorShouldPickStrongestAttributeForLowerWins() {
        List<Card> deck = List.of(
                // Carta leve, curta, pouca vida, baixa ameaça, mas com apenas 1 filhote (melhor no atributo menor-vence)
                builder.card("A6", "A", false, "1.0000", "10.0000", "5.0000", "1.0000", "1.0000"),
                builder.card("C1", "C", false, "70.0000", "90.0000", "55.0000", "125.0000", "2.0000"),
                builder.card("C2", "C", false, "400.0000", "160.0000", "30.0000", "90.0000", "3.0000")
        );

        Attribute chosen = relativeBestSelector.chooseAttribute(deck.getFirst(), deck);

        assertThat(chosen.getId()).isEqualTo(OFFSPRING_ID);
        assertThat(chosen.isHigherWins()).isFalse();
    }

    @Test
    void randomSelectorShouldBeDeterministicWithInjectedSeed() {
        List<Card> deck = builder.build32CardDeck();
        Card sampleCard = deck.getFirst();

        RandomCpuSelector selector1 = new RandomCpuSelector(new Random(12345L));
        RandomCpuSelector selector2 = new RandomCpuSelector(new Random(12345L));

        for (int i = 0; i < 20; i++) {
            assertThat(selector1.chooseAttribute(sampleCard, deck).getId())
                    .isEqualTo(selector2.chooseAttribute(sampleCard, deck).getId());
        }
    }

    @Test
    void playCpuTurnShouldUseRelativeBestSelectorAndResolveRound() {
        Card cpuHeavy = builder.card("B8", "B", false, "125000.0000", "20.0000", "10.0000", "50.0000", "1.0000");
        Card playerLight = builder.card("A3", "A", false, "0.6000", "58.0000", "8.0000", "2.0000", "2.0000");
        Card filler = builder.card("A2", "A", false, "25.0000", "135.0000", "11.0000", "2.5000", "1.0000");
        List<Card> deck = List.of(cpuHeavy, playerLight, filler);

        GameEngine engine = new GameEngine();
        GameState state = builder.state(List.of(playerLight, filler), List.of(cpuHeavy, filler), TurnOwner.CPU, 50, "A");

        RoundOutcome outcome = engine.playCpuTurn(state, deck, relativeBestSelector);

        assertThat(outcome.turnOwner()).isEqualTo(TurnOwner.CPU);
        assertThat(outcome.chosenAttribute().getId()).isEqualTo(WEIGHT_ID);
        assertThat(outcome.result()).isEqualTo(com.ecosupertrunfo.domain.RoundResult.CPU_WIN);
    }
}
