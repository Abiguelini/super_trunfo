package com.ecosupertrunfo.service;

import com.ecosupertrunfo.domain.Attribute;
import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.CardAttributeValue;
import com.ecosupertrunfo.domain.Deck;
import com.ecosupertrunfo.dto.CardResponse;
import com.ecosupertrunfo.dto.DeckDetailResponse;
import com.ecosupertrunfo.dto.DeckSummaryResponse;
import com.ecosupertrunfo.repository.AttributeRepository;
import com.ecosupertrunfo.repository.CardRepository;
import com.ecosupertrunfo.repository.DeckRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeckServiceTest {

    @Mock
    private DeckRepository deckRepository;

    @Mock
    private AttributeRepository attributeRepository;

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private DeckService deckService;

    @Test
    void shouldListDecksWithCardCount() {
        Deck deck = sampleDeck();
        when(deckRepository.findAllByOrderByIdAsc()).thenReturn(List.of(deck));
        when(cardRepository.countByDeckId(1L)).thenReturn(32L);

        List<DeckSummaryResponse> result = deckService.listDecks();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().code()).isEqualTo("brazil-endangered-fauna");
        assertThat(result.getFirst().cardCount()).isEqualTo(32L);
        assertThat(result.getFirst().superTrumpDefeatedByGroup()).isEqualTo("A");
    }

    @Test
    void shouldReturnDeckDetailsWithAttributes() {
        Deck deck = sampleDeck();
        Attribute weight = new Attribute(1L, deck, "average_weight_kg", "Peso médio", "kg", true, (short) 1);
        Attribute offspring = new Attribute(4L, deck, "offspring_per_litter", "Filhotes por ninhada/postura", "filhotes/ovos", false, (short) 4);

        when(deckRepository.findById(1L)).thenReturn(Optional.of(deck));
        when(attributeRepository.findAllByDeckIdOrderByDisplayOrderAsc(1L)).thenReturn(List.of(weight, offspring));
        when(cardRepository.countByDeckId(1L)).thenReturn(32L);

        DeckDetailResponse result = deckService.getDeckById(1L);

        assertThat(result.name()).isEqualTo("Animais Ameaçados do Brasil");
        assertThat(result.attributes()).hasSize(2);
        assertThat(result.attributes().get(0).higherWins()).isTrue();
        assertThat(result.attributes().get(1).higherWins()).isFalse();
    }

    @Test
    void shouldThrowNotFoundWhenDeckDoesNotExist() {
        when(deckRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deckService.getDeckById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void shouldListCardsOrderedByDisplayOrderWithoutExtraDeckCheckWhenNonEmpty() {
        Deck deck = sampleDeck();
        Attribute weight = new Attribute(1L, deck, "average_weight_kg", "Peso médio", "kg", true, (short) 1);
        Attribute threat = new Attribute(5L, deck, "threat_level", "Nível de ameaça", "escala 1-4", true, (short) 5);

        Card card = new Card(10L, deck, "A1", "A", "Onça-pintada", "Panthera onca",
                "Mamíferos Terrestres", "/images/a1.svg", false, "Fato", "https://fonte.test",
                List.of(
                        // Ordem propositalmente invertida para validar ordenação no DTO
                        new CardAttributeValue(2L, null, threat, new BigDecimal("1.0000"), "https://mma.test"),
                        new CardAttributeValue(1L, null, weight, new BigDecimal("83.0000"), "https://adw.test")
                ));

        when(cardRepository.findAllByDeckIdWithAttributesOrderByCode(1L)).thenReturn(List.of(card));

        List<CardResponse> result = deckService.listCardsByDeckId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().attributes()).extracting("displayOrder")
                .containsExactly((short) 1, (short) 5);
        verifyNoInteractions(deckRepository);
    }

    @Test
    void shouldThrowNotFoundWhenListingCardsOfNonExistentDeck() {
        when(cardRepository.findAllByDeckIdWithAttributesOrderByCode(99L)).thenReturn(List.of());
        when(deckRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> deckService.listCardsByDeckId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    private Deck sampleDeck() {
        return new Deck(1L, "brazil-endangered-fauna", "Animais Ameaçados do Brasil",
                "Descrição", "A", OffsetDateTime.now());
    }
}
