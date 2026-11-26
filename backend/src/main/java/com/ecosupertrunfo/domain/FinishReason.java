package com.ecosupertrunfo.domain;

/**
 * Motivo pelo qual a partida foi encerrada (nulo enquanto status = IN_PROGRESS).
 */
public enum FinishReason {
    /** Um dos jogadores perdeu sua última carta em uma rodada com vencedor. */
    CARDS_DEPLETED,
    /** Um (ou ambos) empatou com sua última carta e ficou sem cartas para desempatar. */
    TIE_ON_LAST_CARD,
    /** A partida atingiu o limite configurável maxRounds. */
    MAX_ROUNDS_REACHED
}
