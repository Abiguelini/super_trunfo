package com.ecosupertrunfo.service;

import com.ecosupertrunfo.domain.Attribute;
import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.CardAttributeValue;
import com.ecosupertrunfo.domain.Deck;
import com.ecosupertrunfo.domain.GameState;
import com.ecosupertrunfo.domain.GameStatus;
import com.ecosupertrunfo.domain.TurnOwner;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Helper/Builder de cartas e baralhos em memória para testes unitários puros (sem JPA/banco).
 */
final class TestDeckBuilder {

    static final Long WEIGHT_ID = 1L;
    static final Long LENGTH_ID = 2L;
    static final Long LIFESPAN_ID = 3L;
    static final Long OFFSPRING_ID = 4L;
    static final Long THREAT_ID = 5L;

    private static final AtomicLong CARD_ID_SEQ = new AtomicLong(1);
    private static final AtomicLong VALUE_ID_SEQ = new AtomicLong(1);

    private final Deck deck;
    private final Attribute weightAttr;
    private final Attribute lengthAttr;
    private final Attribute lifespanAttr;
    private final Attribute offspringAttr;
    private final Attribute threatAttr;

    TestDeckBuilder() {
        this.deck = new Deck(
                1L,
                "brazil-endangered-fauna",
                "Animais Ameaçados do Brasil",
                "Baralho em memória para testes unitários",
                "A",
                OffsetDateTime.now()
        );
        this.weightAttr = new Attribute(WEIGHT_ID, deck, "average_weight_kg", "Peso médio", "kg", true, (short) 1);
        this.lengthAttr = new Attribute(LENGTH_ID, deck, "average_length_cm", "Comprimento médio", "cm", true, (short) 2);
        this.lifespanAttr = new Attribute(LIFESPAN_ID, deck, "lifespan_years", "Longevidade documentada", "anos", true, (short) 3);
        this.offspringAttr = new Attribute(OFFSPRING_ID, deck, "offspring_per_litter", "Filhotes por ninhada/postura", "filhotes/ovos", false, (short) 4);
        this.threatAttr = new Attribute(THREAT_ID, deck, "threat_level", "Nível de ameaça", "escala 1-4", true, (short) 5);
    }

    Card card(String code,
              String group,
              boolean superTrump,
              String weight,
              String length,
              String lifespan,
              String offspring,
              String threat) {
        List<CardAttributeValue> values = new ArrayList<>();
        Card card = new Card(
                CARD_ID_SEQ.getAndIncrement(),
                deck,
                code,
                group,
                "Espécie " + code,
                "Species " + code.toLowerCase(),
                "Grupo " + group,
                "/images/" + code.toLowerCase() + ".svg",
                superTrump,
                "Fato educativo da carta " + code,
                "https://example.org/" + code.toLowerCase(),
                values
        );
        values.add(new CardAttributeValue(VALUE_ID_SEQ.getAndIncrement(), card, weightAttr, new BigDecimal(weight), "https://example.org/w"));
        values.add(new CardAttributeValue(VALUE_ID_SEQ.getAndIncrement(), card, lengthAttr, new BigDecimal(length), "https://example.org/l"));
        values.add(new CardAttributeValue(VALUE_ID_SEQ.getAndIncrement(), card, lifespanAttr, new BigDecimal(lifespan), "https://example.org/v"));
        values.add(new CardAttributeValue(VALUE_ID_SEQ.getAndIncrement(), card, offspringAttr, new BigDecimal(offspring), "https://example.org/o"));
        values.add(new CardAttributeValue(VALUE_ID_SEQ.getAndIncrement(), card, threatAttr, new BigDecimal(threat), "https://example.org/t"));
        return card;
    }

    /**
     * Gera um baralho completo de 32 cartas (A1..D8, D1 = Super Trunfo) com valores variados
     * e empates possíveis em atributos como ninhada e nível de ameaça.
     */
    List<Card> build32CardDeck() {
        List<Card> cards = new ArrayList<>(32);
        String[] groups = {"A", "B", "C", "D"};
        int index = 0;

        for (String group : groups) {
            for (int num = 1; num <= 8; num++) {
                String code = group + num;
                boolean isSuperTrump = "D1".equals(code);
                String weight = String.format("%d.5000", (index + 1) * 10);
                String length = String.format("%d.0000", 20 + ((index * 17) % 250));
                String lifespan = String.format("%d.0000", 5 + ((index * 7) % 75));
                // Valores repetidos propositalmente (1..4) para gerar empates naturais nas simulações
                String offspring = String.format("%d.0000", 1 + (index % 4));
                String threat = String.format("%d.0000", 1 + (index % 4));

                cards.add(card(code, group, isSuperTrump, weight, length, lifespan, offspring, threat));
                index++;
            }
        }
        return cards;
    }

    GameState state(List<Card> playerCards,
                    List<Card> cpuCards,
                    TurnOwner currentTurn,
                    int maxRounds,
                    String superTrumpDefeatedByGroup) {
        return new GameState(
                playerCards,
                cpuCards,
                List.of(),
                allAttributeIds(),
                superTrumpDefeatedByGroup,
                maxRounds,
                currentTurn,
                GameStatus.IN_PROGRESS,
                null,
                0
        );
    }

    Set<Long> allAttributeIds() {
        return new LinkedHashSet<>(List.of(WEIGHT_ID, LENGTH_ID, LIFESPAN_ID, OFFSPRING_ID, THREAT_ID));
    }
}
