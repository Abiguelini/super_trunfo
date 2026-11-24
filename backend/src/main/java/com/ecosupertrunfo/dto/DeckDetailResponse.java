package com.ecosupertrunfo.dto;

import com.ecosupertrunfo.domain.Attribute;
import com.ecosupertrunfo.domain.Deck;

import java.util.List;

public record DeckDetailResponse(
        Long id,
        String code,
        String name,
        String description,
        String superTrumpDefeatedByGroup,
        long cardCount,
        List<AttributeResponse> attributes
) {
    public static DeckDetailResponse from(Deck deck, long cardCount, List<Attribute> attributes) {
        return new DeckDetailResponse(
                deck.getId(),
                deck.getCode(),
                deck.getName(),
                deck.getDescription(),
                deck.getSuperTrumpDefeatedByGroup(),
                cardCount,
                attributes.stream().map(AttributeResponse::from).toList()
        );
    }
}
