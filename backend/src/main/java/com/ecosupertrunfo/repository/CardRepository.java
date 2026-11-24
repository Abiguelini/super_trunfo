package com.ecosupertrunfo.repository;

import com.ecosupertrunfo.domain.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {

    long countByDeckId(Long deckId);

    /**
     * Carrega cartas + valores + atributos em uma única consulta SQL (evita problema N+1),
     * já ordenadas pelo código da carta (A1..D8) e pela ordem de exibição dos atributos (1..5).
     */
    @Query("""
            SELECT DISTINCT c
            FROM Card c
            JOIN FETCH c.attributeValues av
            JOIN FETCH av.attribute a
            WHERE c.deck.id = :deckId
            ORDER BY c.code ASC, a.displayOrder ASC
            """)
    List<Card> findAllByDeckIdWithAttributesOrderByCode(@Param("deckId") Long deckId);

    /**
     * Busca uma carta específica já com seus 5 valores e atributos em uma única consulta SQL.
     */
    @Query("""
            SELECT DISTINCT c
            FROM Card c
            JOIN FETCH c.attributeValues av
            JOIN FETCH av.attribute a
            WHERE c.id = :cardId
            ORDER BY a.displayOrder ASC
            """)
    Optional<Card> findByIdWithAttributes(@Param("cardId") Long cardId);
}
