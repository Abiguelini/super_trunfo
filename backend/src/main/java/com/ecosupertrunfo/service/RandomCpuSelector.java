package com.ecosupertrunfo.service;

import com.ecosupertrunfo.domain.Attribute;
import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.CardAttributeValue;

import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Estratégia alternativa do computador: escolhe um atributo aleatório da carta atual.
 * Recebe Random injetado para permitir testes 100% determinísticos com seed fixa.
 */
public class RandomCpuSelector implements CpuAttributeSelector {

    private final Random random;

    public RandomCpuSelector(Random random) {
        this.random = random;
    }

    @Override
    public Attribute chooseAttribute(Card cpuCard, List<Card> deckCards) {
        if (cpuCard == null || cpuCard.getAttributeValues().isEmpty()) {
            throw new IllegalArgumentException("A carta do computador precisa possuir atributos.");
        }

        // Ordena antes de sortear para garantir que a mesma seed produza sempre a mesma escolha
        List<Attribute> orderedAttributes = cpuCard.getAttributeValues().stream()
                .map(CardAttributeValue::getAttribute)
                .sorted(Comparator.comparingInt(Attribute::getDisplayOrder))
                .toList();

        return orderedAttributes.get(random.nextInt(orderedAttributes.size()));
    }
}
