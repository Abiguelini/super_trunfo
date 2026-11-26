package com.ecosupertrunfo.domain;

/**
 * Identifica de quem é a vez de escolher o atributo ou quem venceu a partida.
 * Os nomes coincidem com os valores das constraints SQL na migration V2.
 */
public enum TurnOwner {
    PLAYER,
    CPU
}
