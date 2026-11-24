package com.ecosupertrunfo.service;

import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.dto.CardResponse;
import com.ecosupertrunfo.repository.CardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço de leitura individual de cartas.
 */
@Service
@Transactional(readOnly = true)
public class CardService {

    private final CardRepository cardRepository;

    public CardService(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    public CardResponse getCardById(Long cardId) {
        Card card = cardRepository.findByIdWithAttributes(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Carta não encontrada com id: " + cardId));

        return CardResponse.from(card);
    }
}
