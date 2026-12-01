package com.ecosupertrunfo.controller;

import com.ecosupertrunfo.service.GameConflictException;
import com.ecosupertrunfo.service.InvalidGameActionException;
import com.ecosupertrunfo.service.ResourceNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Padroniza respostas de erro da API no formato RFC 7807 (ProblemDetail / application/problem+json).
 * @Order(HIGHEST_PRECEDENCE) garante prioridade sobre o handler padrão do Spring para MethodArgumentNotValidException.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(ResourceNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Recurso não encontrado");
        problem.setType(URI.create("https://ecosupertrunfo.local/errors/resource-not-found"));
        return problem;
    }

    @ExceptionHandler(InvalidGameActionException.class)
    public ProblemDetail handleInvalidGameAction(InvalidGameActionException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Jogada inválida");
        problem.setType(URI.create("https://ecosupertrunfo.local/errors/invalid-game-action"));
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Dados de entrada inválidos.");
        problem.setTitle("Erro de validação");
        problem.setType(URI.create("https://ecosupertrunfo.local/errors/validation-error"));
        problem.setProperty("errors", fieldErrors);
        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String detail = "Valor inválido para o parâmetro '" + ex.getName() + "': " + ex.getValue();
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setTitle("Parâmetro inválido");
        problem.setType(URI.create("https://ecosupertrunfo.local/errors/invalid-parameter"));
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableMessage(HttpMessageNotReadableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido. Verifique os campos enviados (ex.: difficulty deve ser EASY ou NORMAL).");
        problem.setTitle("Requisição malformada");
        problem.setType(URI.create("https://ecosupertrunfo.local/errors/malformed-request"));
        return problem;
    }

    @ExceptionHandler(GameConflictException.class)
    public ProblemDetail handleGameConflict(GameConflictException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Conflito de estado da partida");
        problem.setType(URI.create("https://ecosupertrunfo.local/errors/game-conflict"));
        return problem;
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLockConflict(OptimisticLockingFailureException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "Conflito de concorrência: outra jogada foi processada simultaneamente para esta partida. Atualize o estado e tente novamente.");
        problem.setTitle("Jogada duplicada ou concorrente");
        problem.setType(URI.create("https://ecosupertrunfo.local/errors/concurrent-play"));
        return problem;
    }
}
