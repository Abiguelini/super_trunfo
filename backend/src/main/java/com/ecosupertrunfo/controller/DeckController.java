package com.ecosupertrunfo.controller;

import com.ecosupertrunfo.dto.CardResponse;
import com.ecosupertrunfo.dto.DeckDetailResponse;
import com.ecosupertrunfo.dto.DeckSummaryResponse;
import com.ecosupertrunfo.service.DeckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/decks")
@Tag(name = "Decks", description = "Consulta de baralhos e cartas disponíveis")
public class DeckController {

    private final DeckService deckService;

    public DeckController(DeckService deckService) {
        this.deckService = deckService;
    }

    @GetMapping
    @Operation(summary = "Lista todos os baralhos disponíveis")
    public List<DeckSummaryResponse> listDecks() {
        return deckService.listDecks();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retorna os detalhes de um baralho e seus 5 atributos")
    public DeckDetailResponse getDeckById(@PathVariable Long id) {
        return deckService.getDeckById(id);
    }

    @GetMapping("/{id}/cards")
    @Operation(summary = "Lista todas as cartas de um baralho ordenadas por código e atributos")
    public List<CardResponse> listCardsByDeckId(@PathVariable Long id) {
        return deckService.listCardsByDeckId(id);
    }
}
