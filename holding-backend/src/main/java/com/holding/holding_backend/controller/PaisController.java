package com.holding.holding_backend.controller;

import com.holding.holding_backend.model.Pais;
import com.holding.holding_backend.service.PaisService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión CRUD de los Países del Holding.
 */
@RestController
@RequestMapping("/api/paises") // Ruta base para gestión de países
@CrossOrigin(origins = "*")
public class PaisController {

    // --- BLOQUE 1: INYECCIÓN DE DEPENDENCIAS ---
    private final PaisService paisService;

    public PaisController(PaisService paisService) {
        this.paisService = paisService;
    }

    // --- BLOQUE 2: ENDPOINTS DE LECTURA (GET) ---
    /**
     * Lista todos los países registrados.
     * Ruta: GET /api/paises
     */
    @GetMapping
    public ResponseEntity<List<Pais>> listarTodos() {
        return ResponseEntity.ok(paisService.listarTodos());
    }

    /**
     * Obtiene un país por su ID.
     * Ruta: GET /api/paises/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Pais> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(paisService.buscarPorId(id));
    }

    // --- BLOQUE 3: ENDPOINTS DE ESCRITURA (POST, PUT, DELETE) ---
    /**
     * Da de alta un nuevo país.
     * Ruta: POST /api/paises
     */
    @PostMapping
    public ResponseEntity<Pais> crear(@RequestBody Pais pais) {
        Pais creado = paisService.crear(pais);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    /**
     * Actualiza un país existente.
     * Ruta: PUT /api/paises/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Pais> actualizar(@PathVariable Long id, @RequestBody Pais pais) {
        return ResponseEntity.ok(paisService.actualizar(id, pais));
    }

    /**
     * Elimina un país por su ID.
     * Ruta: DELETE /api/paises/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        paisService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
