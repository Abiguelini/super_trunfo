package com.ecosupertrunfo.service;

import com.ecosupertrunfo.domain.Attribute;
import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.CardAttributeValue;
import com.ecosupertrunfo.domain.Deck;
import com.ecosupertrunfo.dto.CardResponse;
import com.ecosupertrunfo.repository.CardRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private CardService cardService;

    @Test
    void shouldReturnCardWithOrderedAttributes() {
        Deck deck = new Deck(1L, "brazil-endangered-fauna", "Animais Ameaçados do Brasil",
                "Descrição", "A", OffsetDateTime.now());
        Attribute weight = new Attribute(1L, deck, "average_weight_kg", "Peso médio", "kg", true, (short) 1);
        Attribute length = new Attribute(2L, deck, "average_length_cm", "Comprimento médio", "cm", true, (short) 2);

        Card card = new Card(25L, deck, "D1", "D", "Ararinha-azul", "Cyanopsitta spixii",
                "Aves", "/images/d1.svg", true, "Fato educativo", "https://wikiaves.com.br/wiki/ararinha-azul",
                List.of(
                        new CardAttributeValue(2L, null, length, new BigDecimal("56.0000"), "https://wikiaves.test"),
                        new CardAttributeValue(1L, null, weight, new BigDecimal("0.3480"), "https://adw.test")
                ));

        when(cardRepository.findByIdWithAttributes(25L)).thenReturn(Optional.of(card));

        CardResponse response = cardService.getCardById(25L);

        assertThat(response.code()).isEqualTo("D1");
        assertThat(response.superTrump()).isTrue();
        assertThat(response.attributes()).hasSize(2);
        assertThat(response.attributes().get(0).code()).isEqualTo("average_weight_kg");
        assertThat(response.attributes().get(0).value()).isEqualByComparingTo("0.3480");
        assertThat(response.attributes().get(1).code()).isEqualTo("average_length_cm");
    }

    @Test
    void shouldThrowNotFoundWhenCardDoesNotExist() {
        when(cardRepository.findByIdWithAttributes(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cardService.getCardById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }
}
