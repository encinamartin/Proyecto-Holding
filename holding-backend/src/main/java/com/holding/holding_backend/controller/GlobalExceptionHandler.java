package com.holding.holding_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Manejador global de excepciones para los controladores REST.
 * Captura errores de validación de negocio y devuelve respuestas HTTP limpias al cliente Swing.
 */
@RestControllerAdvice // Intercepta excepciones lanzadas desde cualquier @RestController
public class GlobalExceptionHandler {

    // --- BLOQUE 1: CAPTURA DE ERRORES DE REGLAS DE NEGOCIO ---
    /**
     * Convierte cualquier RuntimeException en una respuesta JSON con código 400 (Bad Request).
     *
     * @param ex Excepción capturada desde la capa de servicio.
     * @return ResponseEntity con un mapa {"error": "mensaje descriptivo"}.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> manejarErrorNegocio(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }
}