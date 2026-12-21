package com.holding.holding_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

// Intercepta excepciones de cualquier controlador REST para devolver respuestas JSON limpias.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Convierte excepciones en tiempo de ejecución en HTTP 400 con el mensaje de error en JSON.
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> manejarErrorNegocio(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }
}