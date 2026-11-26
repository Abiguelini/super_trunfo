package com.ecosupertrunfo.service;

import com.ecosupertrunfo.domain.Attribute;
import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.CardAttributeValue;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * Estratégia padrão do computador: escolhe o atributo em que a carta atual
 * vence o maior número de cartas do baralho (respeitando higherWins).
 *
 * Decisão didática:
 * Em vez de normalizar por (valor - min) / (max - min), contamos quantas cartas do baralho
 * o atributo vence. Isso evita distorção por valores extremos (ex.: 125.000 kg da baleia-azul
 * achataria o peso relativo de todos os outros animais).
 */
@Component
public class RelativeBestCpuSelector implements CpuAttributeSelector {

    @Override
    public Attribute chooseAttribute(Card cpuCard, List<Card> deckCards) {
        if (cpuCard == null || cpuCard.getAttributeValues().isEmpty()) {
            throw new IllegalArgumentException("A carta do computador precisa possuir atributos.");
        }
        if (deckCards == null || deckCards.isEmpty()) {
            throw new IllegalArgumentException("A lista de cartas do baralho não pode estar vazia.");
        }

        List<CardAttributeValue> orderedValues = cpuCard.getAttributeValues().stream()
                .sorted(Comparator.comparingInt(av -> av.getAttribute().getDisplayOrder()))
                .toList();

        Attribute bestAttribute = orderedValues.getFirst().getAttribute();
        long bestWinCount = -1;

        for (CardAttributeValue candidate : orderedValues) {
            Attribute attribute = candidate.getAttribute();
            long winsAgainstDeck = countWinsInDeck(attribute, candidate.getNumericValue(), deckCards);

            // Em caso de empate na contagem de vitórias, mantém o menor displayOrder (determinístico)
            if (winsAgainstDeck > bestWinCount) {
                bestWinCount = winsAgainstDeck;
                bestAttribute = attribute;
            }
        }

        return bestAttribute;
    }

    private long countWinsInDeck(Attribute attribute, BigDecimal myValue, List<Card> deckCards) {
        long wins = 0;
        for (Card otherCard : deckCards) {
            BigDecimal otherValue = findAttributeValue(otherCard, attribute.getId());
            if (otherValue == null) {
                continue;
            }
            int comparison = myValue.compareTo(otherValue);
            boolean beatsOther = attribute.isHigherWins() ? comparison > 0 : comparison < 0;
            if (beatsOther) {
                wins++;
            }
        }
        return wins;
    }

    private BigDecimal findAttributeValue(Card card, Long attributeId) {
        for (CardAttributeValue av : card.getAttributeValues()) {
            if (attributeId.equals(av.getAttribute().getId())) {
                return av.getNumericValue();
            }
        }
        return null;
    }
}
