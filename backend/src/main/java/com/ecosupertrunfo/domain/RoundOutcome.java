package com.ecosupertrunfo.domain;

import java.math.BigDecimal;

/**
 * Retorno imutável com tudo o que aconteceu em uma rodada (usado na API da Fase 4 e nos testes).
 */
public record RoundOutcome(
        int roundNumber,
        TurnOwner turnOwner,
        Card playerCard,
        Card cpuCard,
        Attribute chosenAttribute,
        BigDecimal playerValue,
        BigDecimal cpuValue,
        RoundResult result,
        boolean decidedBySuperTrump,
        Card winnerCard,
        int tiePileSizeAfter,
        int playerCardsRemaining,
        int cpuCardsRemaining,
        TurnOwner nextTurn,
        GameStatus gameStatusAfter,
        TurnOwner gameWinnerAfter,
        FinishReason finishReasonAfter
) {
}
