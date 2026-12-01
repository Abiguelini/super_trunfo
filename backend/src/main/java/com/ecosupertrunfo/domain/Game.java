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
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

/**
 * Representa uma partida persistida no PostgreSQL (tabela games).
 */
@Entity
@Table(name = "games")
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "deck_id", nullable = false)
    private Deck deck;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private GameStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_turn", nullable = false, length = 10)
    private TurnOwner currentTurn;

    @Enumerated(EnumType.STRING)
    @Column(name = "winner", length = 10)
    private TurnOwner winner;

    @Enumerated(EnumType.STRING)
    @Column(name = "finish_reason", length = 30)
    private FinishReason finishReason;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "super_trump_defeated_by_group", nullable = false, length = 1, columnDefinition = "CHAR(1)")
    private String superTrumpDefeatedByGroup;

    @Column(name = "max_rounds", nullable = false)
    private int maxRounds;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", nullable = false, length = 10)
    private CpuDifficulty difficulty;

    // Atualizado em toda rodada (inclusive empate), garantindo que o @Version sempre incremente
    @Column(name = "round_count", nullable = false)
    private int roundCount;

    // Controle de concorrência otimista: requisições simultâneas para a mesma rodada falham com 409 Conflict
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "finished_at")
    private OffsetDateTime finishedAt;

    protected Game() {
        // Construtor exigido pelo JPA
    }

    public Game(Deck deck, Player player, String superTrumpDefeatedByGroup, int maxRounds) {
        this(deck, player, superTrumpDefeatedByGroup, maxRounds, CpuDifficulty.NORMAL);
    }

    public Game(Deck deck,
                Player player,
                String superTrumpDefeatedByGroup,
                int maxRounds,
                CpuDifficulty difficulty) {
        this.deck = deck;
        this.player = player;
        this.status = GameStatus.IN_PROGRESS;
        this.currentTurn = TurnOwner.PLAYER;
        this.superTrumpDefeatedByGroup = superTrumpDefeatedByGroup;
        this.maxRounds = maxRounds;
        this.difficulty = difficulty != null ? difficulty : CpuDifficulty.NORMAL;
        this.roundCount = 0;
        this.createdAt = OffsetDateTime.now();
    }

    public void applyState(GameState state) {
        this.currentTurn = state.getCurrentTurn();
        this.roundCount = state.getRoundCount();
        this.status = state.getStatus();
        this.winner = state.getWinner();
        this.finishReason = state.getFinishReason();
        if (state.getStatus() == GameStatus.FINISHED && this.finishedAt == null) {
            this.finishedAt = OffsetDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Deck getDeck() {
        return deck;
    }

    public Player getPlayer() {
        return player;
    }

    public GameStatus getStatus() {
        return status;
    }

    public TurnOwner getCurrentTurn() {
        return currentTurn;
    }

    public TurnOwner getWinner() {
        return winner;
    }

    public FinishReason getFinishReason() {
        return finishReason;
    }

    public String getSuperTrumpDefeatedByGroup() {
        return superTrumpDefeatedByGroup;
    }

    public int getMaxRounds() {
        return maxRounds;
    }

    public CpuDifficulty getDifficulty() {
        return difficulty;
    }

    public int getRoundCount() {
        return roundCount;
    }

    public Long getVersion() {
        return version;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getFinishedAt() {
        return finishedAt;
    }
}
