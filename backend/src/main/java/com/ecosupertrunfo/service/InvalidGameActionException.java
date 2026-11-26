package com.ecosupertrunfo.service;

/**
 * Exceção lançada quando a requisição traz um dado de jogada inválido (ex.: attributeId fora do baralho -> HTTP 400).
 */
public class InvalidGameActionException extends RuntimeException {

    public InvalidGameActionException(String message) {
        super(message);
    }
}
