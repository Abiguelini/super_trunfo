package com.ecosupertrunfo.controller;

import com.ecosupertrunfo.dto.CardResponse;
import com.ecosupertrunfo.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cards")
@Tag(name = "Cards", description = "Consulta individual de cartas")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retorna uma carta específica com seus 5 atributos e fontes")
    public CardResponse getCardById(@PathVariable Long id) {
        return cardService.getCardById(id);
    }
}
