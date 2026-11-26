package com.ecosupertrunfo.dto;

import com.ecosupertrunfo.domain.Card;
import com.ecosupertrunfo.domain.RoundOutcome;
import com.ecosupertrunfo.domain.RoundResult;
import com.ecosupertrunfo.domain.TurnOwner;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * Resultado completo de uma rodada já resolvida.
 * Em caso de empate (result = DRAW), winnerFunFact e winnerFunFactSource são null.
 */
public record RoundResponse(
        int roundNumber,
        TurnOwner turnOwner,
        AttributeResponse chosenAttribute,
        CardResponse playerCard,
        CardResponse cpuCard,
        BigDecimal playerValue,
        BigDecimal cpuValue,
        RoundResult result,
        boolean decidedBySuperTrump,
        @Schema(description = "Curiosidade 'Você sabia?' da carta vencedora (null em caso de empate)")
        String winnerFunFact,
        @Schema(description = "Fonte oficial do 'Você sabia?' da carta vencedora (null em caso de empate)")
        String winnerFunFactSource,
        int tiePileSizeAfter,
        GameStateResponse gameState
) {
    public static RoundResponse from(RoundOutcome outcome, GameStateResponse updatedGameState) {
        Card winnerCard = outcome.winnerCard();
        // Em empate (DRAW), não há carta vencedora -> funFact e fonte permanecem null
        String winnerFunFact = winnerCard != null ? winnerCard.getFunFact() : null;
        String winnerFunFactSource = winnerCard != null ? winnerCard.getFunFactSource() : null;

        return new RoundResponse(
                outcome.roundNumber(),
                outcome.turnOwner(),
                AttributeResponse.from(outcome.chosenAttribute()),
                CardResponse.from(outcome.playerCard()),
                CardResponse.from(outcome.cpuCard()),
                outcome.playerValue(),
                outcome.cpuValue(),
                outcome.result(),
                outcome.decidedBySuperTrump(),
                winnerFunFact,
                winnerFunFactSource,
                outcome.tiePileSizeAfter(),
                updatedGameState
        );
    }
}
