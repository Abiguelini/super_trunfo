package com.ecosupertrunfo.integration;

import com.ecosupertrunfo.domain.Deck;
import com.ecosupertrunfo.repository.DeckRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes end-to-end dos endpoints de leitura da Fase 2 com MockMvc e PostgreSQL 16 real.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CatalogApiIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DeckRepository deckRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldListDecks() throws Exception {
        mockMvc.perform(get("/api/decks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code", is("brazil-endangered-fauna")))
                .andExpect(jsonPath("$[0].cardCount", is(32)))
                .andExpect(jsonPath("$[0].superTrumpDefeatedByGroup", is("A")));
    }

    @Test
    void shouldGetDeckDetailWithFiveOrderedAttributes() throws Exception {
        Long deckId = getSeedDeckId();

        mockMvc.perform(get("/api/decks/{id}", deckId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is("brazil-endangered-fauna")))
                .andExpect(jsonPath("$.cardCount", is(32)))
                .andExpect(jsonPath("$.attributes", hasSize(5)))
                .andExpect(jsonPath("$.attributes[*].displayOrder", contains(1, 2, 3, 4, 5)))
                .andExpect(jsonPath("$.attributes[2].name", is("Longevidade documentada")))
                .andExpect(jsonPath("$.attributes[3].code", is("offspring_per_litter")))
                .andExpect(jsonPath("$.attributes[3].higherWins", is(false)));
    }

    @Test
    void shouldListAll32CardsOrderedInSingleSqlQueryWithC7Precision() throws Exception {
        Long deckId = getSeedDeckId();

        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        mockMvc.perform(get("/api/decks/{id}/cards", deckId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(32)))
                // Ordenação por código: A1 primeiro, D8 por último
                .andExpect(jsonPath("$[0].code", is("A1")))
                .andExpect(jsonPath("$[0].attributes", hasSize(5)))
                .andExpect(jsonPath("$[0].attributes[*].displayOrder", contains(1, 2, 3, 4, 5)))
                .andExpect(jsonPath("$[0].attributes[0].unit", is("kg")))
                .andExpect(jsonPath("$[0].attributes[0].higherWins", is(true)))
                .andExpect(jsonPath("$[0].attributes[3].higherWins", is(false)))
                // C7 está na posição 22 (8 do grupo A + 8 do grupo B + 6 anteriores do grupo C)
                .andExpect(jsonPath("$[22].code", is("C7")))
                .andExpect(jsonPath("$[22].attributes[0].code", is("average_weight_kg")))
                .andExpect(jsonPath("$[22].attributes[0].value", is(0.008)))
                // D1 (Super Trunfo) está na posição 24
                .andExpect(jsonPath("$[24].code", is("D1")))
                .andExpect(jsonPath("$[24].superTrump", is(true)))
                .andExpect(jsonPath("$[31].code", is("D8")));

        assertThat(statistics.getPrepareStatementCount())
                .as("GET /api/decks/{id}/cards deve executar apenas 1 consulta SQL (JOIN FETCH)")
                .isEqualTo(1L);
    }

    @Test
    void shouldGetSingleCardById() throws Exception {
        Long deckId = getSeedDeckId();

        // Busca o ID real da primeira carta (A1) para não depender de ID fixo
        String responseJson = mockMvc.perform(get("/api/decks/{id}/cards", deckId))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Long firstCardId = objectMapper.readTree(responseJson).get(0).get("id").asLong();

        mockMvc.perform(get("/api/cards/{id}", firstCardId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is("A1")))
                .andExpect(jsonPath("$.name", is("Onça-pintada")))
                .andExpect(jsonPath("$.attributes", hasSize(5)))
                .andExpect(jsonPath("$.attributes[*].displayOrder", contains(1, 2, 3, 4, 5)));
    }

    @Test
    void shouldReturnProblemDetail404WhenDeckNotFound() throws Exception {
        mockMvc.perform(get("/api/decks/{id}", 99999L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.title", is("Recurso não encontrado")))
                .andExpect(jsonPath("$.detail").isNotEmpty());
    }

    @Test
    void shouldReturnProblemDetail404WhenDeckCardsNotFound() throws Exception {
        mockMvc.perform(get("/api/decks/{id}/cards", 99999L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.title", is("Recurso não encontrado")));
    }

    @Test
    void shouldReturnProblemDetail404WhenCardNotFound() throws Exception {
        mockMvc.perform(get("/api/cards/{id}", 99999L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.title", is("Recurso não encontrado")));
    }

    @Test
    void shouldExposeOpenApiDocs() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title", is("Eco Super Trunfo API")));
    }

    private Long getSeedDeckId() {
        return deckRepository.findAllByOrderByIdAsc().stream()
                .findFirst()
                .map(Deck::getId)
                .orElseThrow();
    }
}
