package com.ecosupertrunfo.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa uma carta do baralho, com seus dados temáticos, "Você sabia?" e valores de atributos.
 */
@Entity
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "deck_id", nullable = false)
    private Deck deck;

    @Column(name = "code", nullable = false, length = 10)
    private String code;

    // @JdbcTypeCode(SqlTypes.CHAR) mantém compatibilidade com CHAR(1)/bpchar do PostgreSQL
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "card_group", nullable = false, length = 1, columnDefinition = "CHAR(1)")
    private String cardGroup;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "scientific_name", length = 150)
    private String scientificName;

    @Column(name = "category", nullable = false, length = 80)
    private String category;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(name = "is_super_trump", nullable = false)
    private boolean superTrump;

    @Column(name = "fun_fact", nullable = false, columnDefinition = "TEXT")
    private String funFact;

    @Column(name = "fun_fact_source", nullable = false, length = 500)
    private String funFactSource;

    @OneToMany(mappedBy = "card", fetch = FetchType.LAZY)
    private List<CardAttributeValue> attributeValues = new ArrayList<>();

    protected Card() {
        // Construtor exigido pelo JPA
    }

    public Card(Long id, Deck deck, String code, String cardGroup, String name,
                String scientificName, String category, String imageUrl,
                boolean superTrump, String funFact, String funFactSource,
                List<CardAttributeValue> attributeValues) {
        this.id = id;
        this.deck = deck;
        this.code = code;
        this.cardGroup = cardGroup;
        this.name = name;
        this.scientificName = scientificName;
        this.category = category;
        this.imageUrl = imageUrl;
        this.superTrump = superTrump;
        this.funFact = funFact;
        this.funFactSource = funFactSource;
        this.attributeValues = attributeValues != null ? attributeValues : new ArrayList<>();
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

    public String getCardGroup() {
        return cardGroup;
    }

    public String getName() {
        return name;
    }

    public String getScientificName() {
        return scientificName;
    }

    public String getCategory() {
        return category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public boolean isSuperTrump() {
        return superTrump;
    }

    public String getFunFact() {
        return funFact;
    }

    public String getFunFactSource() {
        return funFactSource;
    }

    public List<CardAttributeValue> getAttributeValues() {
        return attributeValues;
    }
}
