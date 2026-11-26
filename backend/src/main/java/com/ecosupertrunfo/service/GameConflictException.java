package com.ecosupertrunfo.service;

/**
 * Exceção lançada quando há conflito de estado da partida: turno errado, partida já finalizada
 * ou jogada duplicada/concorrente (-> HTTP 409 Conflict).
 */
public class GameConflictException extends RuntimeException {

    public GameConflictException(String message) {
        super(message);
    }
}
