package com.ecosupertrunfo.dto;

import com.ecosupertrunfo.domain.GameRound;
import com.ecosupertrunfo.domain.RoundResult;
import com.ecosupertrunfo.domain.TurnOwner;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record GameRoundSummaryResponse(
        int roundNumber,
        TurnOwner turnOwner,
        String playerCardCode,
        String playerCardName,
        String cpuCardCode,
        String cpuCardName,
        String chosenAttributeCode,
        String chosenAttributeName,
        String chosenAttributeUnit,
        BigDecimal playerValue,
        BigDecimal cpuValue,
        RoundResult result,
        boolean decidedBySuperTrump,
        int tiePileSizeAfter,
        OffsetDateTime createdAt
) {
    public static GameRoundSummaryResponse from(GameRound round) {
        return new GameRoundSummaryResponse(
                round.getRoundNumber(),
                round.getTurnOwner(),
                round.getPlayerCard().getCode(),
                round.getPlayerCard().getName(),
                round.getCpuCard().getCode(),
                round.getCpuCard().getName(),
                round.getChosenAttribute().getCode(),
                round.getChosenAttribute().getName(),
                round.getChosenAttribute().getUnit(),
                round.getPlayerValue(),
                round.getCpuValue(),
                round.getResult(),
                round.isDecidedBySuperTrump(),
                round.getTiePileSizeAfter(),
                round.getCreatedAt()
        );
    }
}
