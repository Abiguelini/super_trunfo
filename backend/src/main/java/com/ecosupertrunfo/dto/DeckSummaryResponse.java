package com.ecosupertrunfo.dto;

import com.ecosupertrunfo.domain.Deck;

public record DeckSummaryResponse(
        Long id,
        String code,
        String name,
        String description,
        String superTrumpDefeatedByGroup,
        long cardCount
) {
    public static DeckSummaryResponse from(Deck deck, long cardCount) {
        return new DeckSummaryResponse(
                deck.getId(),
                deck.getCode(),
                deck.getName(),
                deck.getDescription(),
                deck.getSuperTrumpDefeatedByGroup(),
                cardCount
        );
    }
}
