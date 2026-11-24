package com.ecosupertrunfo.dto;

import com.ecosupertrunfo.domain.Card;

import java.util.Comparator;
import java.util.List;

public record CardResponse(
        Long id,
        Long deckId,
        String code,
        String group,
        String name,
        String scientificName,
        String category,
        String imageUrl,
        boolean superTrump,
        String funFact,
        String funFactSource,
        List<CardAttributeValueResponse> attributes
) {
    public static CardResponse from(Card card) {
        // Garante ordenação por displayOrder mesmo fora da query SQL (ex.: testes unitários com mocks)
        List<CardAttributeValueResponse> orderedAttributes = card.getAttributeValues().stream()
                .sorted(Comparator.comparingInt(av -> av.getAttribute().getDisplayOrder()))
                .map(CardAttributeValueResponse::from)
                .toList();

        return new CardResponse(
                card.getId(),
                card.getDeck().getId(),
                card.getCode(),
                card.getCardGroup(),
                card.getName(),
                card.getScientificName(),
                card.getCategory(),
                card.getImageUrl(),
                card.isSuperTrump(),
                card.getFunFact(),
                card.getFunFactSource(),
                orderedAttributes
        );
    }
}
