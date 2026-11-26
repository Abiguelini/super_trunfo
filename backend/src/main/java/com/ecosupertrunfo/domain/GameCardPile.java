package com.ecosupertrunfo.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Posição exata de uma carta dentro das pilhas de uma partida (PLAYER, CPU ou TIE_PILE).
 */
@Entity
@Table(name = "game_card_piles")
public class GameCardPile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @Enumerated(EnumType.STRING)
    @Column(name = "pile", nullable = false, length = 15)
    private CardPileType pile;

    @Column(name = "position", nullable = false)
    private int position;

    protected GameCardPile() {
        // Construtor exigido pelo JPA
    }

    public GameCardPile(Game game, Card card, CardPileType pile, int position) {
        this.game = game;
        this.card = card;
        this.pile = pile;
        this.position = position;
    }

    public void moveTo(CardPileType newPile, int newPosition) {
        this.pile = newPile;
        this.position = newPosition;
    }

    public Long getId() {
        return id;
    }

    public Game getGame() {
        return game;
    }

    public Card getCard() {
        return card;
    }

    public CardPileType getPile() {
        return pile;
    }

    public int getPosition() {
        return position;
    }
}
