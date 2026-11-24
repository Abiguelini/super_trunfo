package com.ecosupertrunfo.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Representa o valor numérico de um atributo específico em uma carta, junto com a URL da fonte.
 */
@Entity
@Table(name = "card_attribute_values")
public class CardAttributeValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attribute_id", nullable = false)
    private Attribute attribute;

    // BigDecimal preserva exatamente NUMERIC(16,4), evitando arredondamentos em valores pequenos como 0.0080 kg
    @Column(name = "numeric_value", nullable = false, precision = 16, scale = 4)
    private BigDecimal numericValue;

    @Column(name = "source", nullable = false, length = 500)
    private String source;

    protected CardAttributeValue() {
        // Construtor exigido pelo JPA
    }

    public CardAttributeValue(Long id, Card card, Attribute attribute,
                              BigDecimal numericValue, String source) {
        this.id = id;
        this.card = card;
        this.attribute = attribute;
        this.numericValue = numericValue;
        this.source = source;
    }

    public Long getId() {
        return id;
    }

    public Card getCard() {
        return card;
    }

    public Attribute getAttribute() {
        return attribute;
    }

    public BigDecimal getNumericValue() {
        return numericValue;
    }

    public String getSource() {
        return source;
    }
}
