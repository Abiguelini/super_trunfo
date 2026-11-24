package com.ecosupertrunfo.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

/**
 * Representa um baralho temático do jogo (ex.: Animais Ameaçados do Brasil).
 */
@Entity
@Table(name = "decks")
public class Deck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // @JdbcTypeCode(SqlTypes.CHAR) garante compatibilidade com CHAR(1)/bpchar do PostgreSQL no ddl-auto=validate
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "super_trump_defeated_by_group", nullable = false, length = 1, columnDefinition = "CHAR(1)")
    private String superTrumpDefeatedByGroup;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected Deck() {
        // Construtor exigido pelo JPA
    }

    public Deck(Long id, String code, String name, String description,
                String superTrumpDefeatedByGroup, OffsetDateTime createdAt) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
        this.superTrumpDefeatedByGroup = superTrumpDefeatedByGroup;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getSuperTrumpDefeatedByGroup() {
        return superTrumpDefeatedByGroup;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
