package com.ecosupertrunfo.dto;

import com.ecosupertrunfo.domain.CpuDifficulty;
import com.ecosupertrunfo.domain.FinishReason;
import com.ecosupertrunfo.domain.Game;
import com.ecosupertrunfo.domain.GameRound;
import com.ecosupertrunfo.domain.GameStatus;
import com.ecosupertrunfo.domain.RoundResult;
import com.ecosupertrunfo.domain.TurnOwner;

import java.time.OffsetDateTime;
import java.util.List;

public record GameHistoryResponse(
        Long gameId,
        Long deckId,
        String deckName,
        String playerNickname,
        CpuDifficulty difficulty,
        GameStatus status,
        TurnOwner winner,
        FinishReason finishReason,
        int totalRounds,
        int maxRounds,
        long playerWins,
        long cpuWins,
        long draws,
        long superTrumpRounds,
        OffsetDateTime createdAt,
        OffsetDateTime finishedAt,
        List<GameRoundSummaryResponse> rounds
) {
    public static GameHistoryResponse from(Game game, List<GameRound> rounds) {
        long playerWins = rounds.stream().filter(r -> r.getResult() == RoundResult.PLAYER_WIN).count();
        long cpuWins = rounds.stream().filter(r -> r.getResult() == RoundResult.CPU_WIN).count();
        long draws = rounds.stream().filter(r -> r.getResult() == RoundResult.DRAW).count();
        long superTrumpRounds = rounds.stream().filter(GameRound::isDecidedBySuperTrump).count();

        return new GameHistoryResponse(
                game.getId(),
                game.getDeck().getId(),
                game.getDeck().getName(),
                game.getPlayer().getNickname(),
                game.getDifficulty(),
                game.getStatus(),
                game.getWinner(),
                game.getFinishReason(),
                rounds.size(),
                game.getMaxRounds(),
                playerWins,
                cpuWins,
                draws,
                superTrumpRounds,
                game.getCreatedAt(),
                game.getFinishedAt(),
                rounds.stream().map(GameRoundSummaryResponse::from).toList()
        );
    }
}
