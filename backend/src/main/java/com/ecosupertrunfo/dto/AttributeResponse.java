package com.ecosupertrunfo.dto;

import com.ecosupertrunfo.domain.Attribute;

public record AttributeResponse(
        Long id,
        String code,
        String name,
        String unit,
        boolean higherWins,
        short displayOrder
) {
    public static AttributeResponse from(Attribute attribute) {
        return new AttributeResponse(
                attribute.getId(),
                attribute.getCode(),
                attribute.getName(),
                attribute.getUnit(),
                attribute.isHigherWins(),
                attribute.getDisplayOrder()
        );
    }
}
