package com.ecosupertrunfo.service;

import com.ecosupertrunfo.domain.Attribute;
import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.Deck;
import com.ecosupertrunfo.dto.CardResponse;
import com.ecosupertrunfo.dto.DeckDetailResponse;
import com.ecosupertrunfo.dto.DeckSummaryResponse;
import com.ecosupertrunfo.repository.AttributeRepository;
import com.ecosupertrunfo.repository.CardRepository;
import com.ecosupertrunfo.repository.DeckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Serviços de leitura do catálogo de baralhos e cartas por baralho.
 */
@Service
@Transactional(readOnly = true)
public class DeckService {

    private final DeckRepository deckRepository;
    private final AttributeRepository attributeRepository;
    private final CardRepository cardRepository;

    public DeckService(DeckRepository deckRepository,
                       AttributeRepository attributeRepository,
                       CardRepository cardRepository) {
        this.deckRepository = deckRepository;
        this.attributeRepository = attributeRepository;
        this.cardRepository = cardRepository;
    }

    public List<DeckSummaryResponse> listDecks() {
        return deckRepository.findAllByOrderByIdAsc().stream()
                .map(deck -> DeckSummaryResponse.from(deck, cardRepository.countByDeckId(deck.getId())))
                .toList();
    }

    public DeckDetailResponse getDeckById(Long deckId) {
        Deck deck = deckRepository.findById(deckId)
                .orElseThrow(() -> new ResourceNotFoundException("Baralho não encontrado com id: " + deckId));

        List<Attribute> attributes = attributeRepository.findAllByDeckIdOrderByDisplayOrderAsc(deckId);
        long cardCount = cardRepository.countByDeckId(deckId);

        return DeckDetailResponse.from(deck, cardCount, attributes);
    }

    public List<CardResponse> listCardsByDeckId(Long deckId) {
        // Busca primeiro via JOIN FETCH em 1 única query; só consulta existsById se vier vazia
        // para diferenciar "baralho vazio" de "baralho inexistente (404)".
        List<Card> cards = cardRepository.findAllByDeckIdWithAttributesOrderByCode(deckId);
        if (cards.isEmpty() && !deckRepository.existsById(deckId)) {
            throw new ResourceNotFoundException("Baralho não encontrado com id: " + deckId);
        }

        return cards.stream()
                .map(CardResponse::from)
                .toList();
    }
}
