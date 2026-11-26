package com.ecosupertrunfo.service;

import com.ecosupertrunfo.domain.Attribute;
import com.ecosupertrunfo.domain.Card;

import java.util.List;

/**
 * Estratégia usada pelo computador para decidir qual atributo jogar na sua vez.
 */
@FunctionalInterface
public interface CpuAttributeSelector {

    Attribute chooseAttribute(Card cpuCard, List<Card> deckCards);
}
