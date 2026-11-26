package com.ecosupertrunfo.domain;

/**
 * Identifica a pilha em que uma carta está dentro de uma partida.
 * Os nomes coincidem com a constraint CHECK da tabela game_card_piles (V2).
 */
public enum CardPileType {
    PLAYER,
    CPU,
    TIE_PILE
}
