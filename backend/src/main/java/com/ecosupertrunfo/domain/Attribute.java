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

/**
 * Representa um dos 5 atributos numéricos comparáveis de um baralho.
 */
@Entity
@Table(name = "attributes")
public class Attribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "deck_id", nullable = false)
    private Deck deck;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "unit", nullable = false, length = 50)
    private String unit;

    // true = maior valor vence; false = menor valor vence
    @Column(name = "higher_wins", nullable = false)
    private boolean higherWins;

    @Column(name = "display_order", nullable = false)
    private short displayOrder;

    protected Attribute() {
        // Construtor exigido pelo JPA
    }

    public Attribute(Long id, Deck deck, String code, String name, String unit,
                     boolean higherWins, short displayOrder) {
        this.id = id;
        this.deck = deck;
        this.code = code;
        this.name = name;
        this.unit = unit;
        this.higherWins = higherWins;
        this.displayOrder = displayOrder;
    }

    public Long getId() {
        return id;
    }

    public Deck getDeck() {
        return deck;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    public boolean isHigherWins() {
        return higherWins;
    }

    public short getDisplayOrder() {
        return displayOrder;
    }
}
