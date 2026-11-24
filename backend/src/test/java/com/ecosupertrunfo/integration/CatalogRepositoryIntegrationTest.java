package com.ecosupertrunfo.integration;

import com.ecosupertrunfo.domain.Attribute;
import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.CardAttributeValue;
import com.ecosupertrunfo.domain.Deck;
import com.ecosupertrunfo.repository.AttributeRepository;
import com.ecosupertrunfo.repository.CardRepository;
import com.ecosupertrunfo.repository.DeckRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Valida as migrations Flyway V1-V3, o mapeamento JPA (ddl-auto=validate) e a query JOIN FETCH
 * diretamente contra um PostgreSQL 16 real (Testcontainers).
 */
@SpringBootTest
class CatalogRepositoryIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private DeckRepository deckRepository;

    @Autowired
    private AttributeRepository attributeRepository;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void shouldLoadAllSeedDataFromFlywayMigrationsWithExactPrecision() {
        List<Deck> decks = deckRepository.findAllByOrderByIdAsc();
        assertThat(decks).hasSize(1);

        Deck deck = decks.getFirst();
        assertThat(deck.getCode()).isEqualTo("brazil-endangered-fauna");
        assertThat(deck.getSuperTrumpDefeatedByGroup()).isEqualTo("A");

        List<Attribute> attributes = attributeRepository.findAllByDeckIdOrderByDisplayOrderAsc(deck.getId());
        assertThat(attributes).hasSize(5);
        assertThat(attributes).extracting(Attribute::getDisplayOrder)
                .containsExactly((short) 1, (short) 2, (short) 3, (short) 4, (short) 5);

        // Limpa estatísticas do Hibernate para provar que o JOIN FETCH executa apenas 1 consulta SQL
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        List<Card> cards = cardRepository.findAllByDeckIdWithAttributesOrderByCode(deck.getId());

        // Acessa todas as cartas, valores e atributos fora de transação (open-in-view=false):
        // se houvesse lazy loading ou N+1, falharia ou geraria >1 statement.
        long totalValues = cards.stream()
                .mapToLong(card -> card.getAttributeValues().stream()
                        .peek(av -> assertThat(av.getAttribute().getUnit()).isNotBlank())
                        .count())
                .sum();

        assertThat(statistics.getPrepareStatementCount())
                .as("JOIN FETCH deve carregar 32 cartas + 160 valores + 5 atributos em exatamente 1 SQL")
                .isEqualTo(1L);

        assertThat(cards).hasSize(32);
        assertThat(totalValues).isEqualTo(160L);

        // Garante exatamente 1 carta Super Trunfo (D1 - Ararinha-azul)
        List<Card> superTrumps = cards.stream().filter(Card::isSuperTrump).toList();
        assertThat(superTrumps).hasSize(1);
        assertThat(superTrumps.getFirst().getCode()).isEqualTo("D1");
        assertThat(superTrumps.getFirst().getName()).isEqualTo("Ararinha-azul");

        // Garante precisão NUMERIC(16,4): C7 (Lagartixa-da-areia) deve voltar exatamente com 0.0080 kg
        Card c7 = cards.stream()
                .filter(c -> "C7".equals(c.getCode()))
                .findFirst()
                .orElseThrow();
        CardAttributeValue c7Weight = c7.getAttributeValues().stream()
                .filter(av -> "average_weight_kg".equals(av.getAttribute().getCode()))
                .findFirst()
                .orElseThrow();

        assertThat(c7Weight.getNumericValue()).isEqualByComparingTo(new BigDecimal("0.0080"));
        assertThat(c7Weight.getNumericValue().scale()).isEqualTo(4);
    }
}
