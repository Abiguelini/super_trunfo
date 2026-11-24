package com.ecosupertrunfo.service;

/**
 * Exceção lançada quando um baralho ou carta solicitado não existe no banco.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
