package com.ecosupertrunfo.controller;

import com.ecosupertrunfo.dto.CreateGameRequest;
import com.ecosupertrunfo.dto.GameHistoryResponse;
import com.ecosupertrunfo.dto.GameStateResponse;
import com.ecosupertrunfo.dto.PlayRoundRequest;
import com.ecosupertrunfo.dto.RoundResponse;
import com.ecosupertrunfo.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/games")
@Tag(name = "Games", description = "Criação e condução de partidas contra o computador")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria uma nova partida, embaralha e distribui 16 cartas para cada lado")
    public GameStateResponse createGame(@Valid @RequestBody CreateGameRequest request) {
        return gameService.createGame(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retorna o estado atual da partida sem expor a mão do computador")
    public GameStateResponse getGameState(@PathVariable Long id) {
        return gameService.getGameState(id);
    }

    @PostMapping("/{id}/rounds")
    @Operation(summary = "Resolve a próxima rodada (envie attributeId na vez do jogador; omita na vez do computador)")
    public RoundResponse playRound(@PathVariable Long id,
                                   @Valid @RequestBody(required = false) PlayRoundRequest request) {
        return gameService.playRound(id, request);
    }

    @GetMapping("/{id}/history")
    @Operation(summary = "Retorna o histórico completo de rodadas e estatísticas da partida")
    public GameHistoryResponse getGameHistory(@PathVariable Long id) {
        return gameService.getGameHistory(id);
    }
}
