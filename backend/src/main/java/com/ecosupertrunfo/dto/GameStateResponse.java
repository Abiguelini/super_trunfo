package com.ecosupertrunfo.dto;

import com.ecosupertrunfo.domain.CpuDifficulty;
import com.ecosupertrunfo.domain.FinishReason;
import com.ecosupertrunfo.domain.Game;
import com.ecosupertrunfo.domain.GameStatus;
import com.ecosupertrunfo.domain.TurnOwner;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Estado público da partida.
 * Regra de segurança do jogo: nunca expõe a mão nem a carta do topo do computador (CPU),
 * enviando apenas cpuCardCount.
 */
public record GameStateResponse(
        Long gameId,
        Long deckId,
        String deckName,
        String playerNickname,
        @Schema(description = "Dificuldade do computador: EASY ou NORMAL")
        CpuDifficulty difficulty,
        GameStatus status,
        TurnOwner currentTurn,
        TurnOwner winner,
        @Schema(description = "Motivo do encerramento: CARDS_DEPLETED, TIE_ON_LAST_CARD ou MAX_ROUNDS_REACHED (null se em andamento)")
        FinishReason finishReason,
        String superTrumpDefeatedByGroup,
        int roundCount,
        int maxRounds,
        int playerCardCount,
        int cpuCardCount,
        int tiePileSize,
        @Schema(description = "Carta do topo do jogador (null quando a mão do jogador estiver vazia)")
        CardResponse playerTopCard
) {
    public static GameStateResponse from(Game game,
                                         int playerCardCount,
                                         int cpuCardCount,
                                         int tiePileSize,
                                         CardResponse playerTopCard) {
        return new GameStateResponse(
                game.getId(),
                game.getDeck().getId(),
                game.getDeck().getName(),
                game.getPlayer().getNickname(),
                game.getDifficulty(),
                game.getStatus(),
                game.getCurrentTurn(),
                game.getWinner(),
                game.getFinishReason(),
                game.getSuperTrumpDefeatedByGroup(),
                game.getRoundCount(),
                game.getMaxRounds(),
                playerCardCount,
                cpuCardCount,
                tiePileSize,
                playerTopCard
        );
    }
}
