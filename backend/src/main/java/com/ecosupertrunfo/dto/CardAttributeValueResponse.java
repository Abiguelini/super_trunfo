package com.ecosupertrunfo.dto;

import com.ecosupertrunfo.domain.Attribute;
import com.ecosupertrunfo.domain.CardAttributeValue;

import java.math.BigDecimal;

public record CardAttributeValueResponse(
        Long attributeId,
        String code,
        String name,
        String unit,
        boolean higherWins,
        short displayOrder,
        BigDecimal value,
        String source
) {
    public static CardAttributeValueResponse from(CardAttributeValue attributeValue) {
        Attribute attribute = attributeValue.getAttribute();
        return new CardAttributeValueResponse(
                attribute.getId(),
                attribute.getCode(),
                attribute.getName(),
                attribute.getUnit(),
                attribute.isHigherWins(),
                attribute.getDisplayOrder(),
                attributeValue.getNumericValue(),
                attributeValue.getSource()
        );
    }
}
