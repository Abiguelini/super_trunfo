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

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Registro auditável de cada rodada disputada em uma partida (tabela game_rounds).
 */
@Entity
@Table(name = "game_rounds")
public class GameRound {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Column(name = "round_number", nullable = false)
    private int roundNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "turn_owner", nullable = false, length = 10)
    private TurnOwner turnOwner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_card_id", nullable = false)
    private Card playerCard;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cpu_card_id", nullable = false)
    private Card cpuCard;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chosen_attribute_id", nullable = false)
    private Attribute chosenAttribute;

    @Column(name = "player_value", nullable = false, precision = 16, scale = 4)
    private BigDecimal playerValue;

    @Column(name = "cpu_value", nullable = false, precision = 16, scale = 4)
    private BigDecimal cpuValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, length = 15)
    private RoundResult result;

    @Column(name = "decided_by_super_trump", nullable = false)
    private boolean decidedBySuperTrump;

    @Column(name = "tie_pile_size_after", nullable = false)
    private int tiePileSizeAfter;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected GameRound() {
        // Construtor exigido pelo JPA
    }

    public GameRound(Game game, RoundOutcome outcome) {
        this.game = game;
        this.roundNumber = outcome.roundNumber();
        this.turnOwner = outcome.turnOwner();
        this.playerCard = outcome.playerCard();
        this.cpuCard = outcome.cpuCard();
        this.chosenAttribute = outcome.chosenAttribute();
        this.playerValue = outcome.playerValue();
        this.cpuValue = outcome.cpuValue();
        this.result = outcome.result();
        this.decidedBySuperTrump = outcome.decidedBySuperTrump();
        this.tiePileSizeAfter = outcome.tiePileSizeAfter();
        this.createdAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Game getGame() {
        return game;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public TurnOwner getTurnOwner() {
        return turnOwner;
    }

    public Card getPlayerCard() {
        return playerCard;
    }

    public Card getCpuCard() {
        return cpuCard;
    }

    public Attribute getChosenAttribute() {
        return chosenAttribute;
    }

    public BigDecimal getPlayerValue() {
        return playerValue;
    }

    public BigDecimal getCpuValue() {
        return cpuValue;
    }

    public RoundResult getResult() {
        return result;
    }

    public boolean isDecidedBySuperTrump() {
        return decidedBySuperTrump;
    }

    public int getTiePileSizeAfter() {
        return tiePileSizeAfter;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
