package com.holding.holding_backend.controller;

import com.holding.holding_backend.model.AreaMercado;
import com.holding.holding_backend.service.AreaMercadoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión CRUD de las Áreas de Mercado del Holding.
 */
@RestController
@RequestMapping("/api/areas") // Ruta base para áreas de mercado
@CrossOrigin(origins = "*")
public class AreaMercadoController {

    // --- BLOQUE 1: INYECCIÓN DE DEPENDENCIAS ---
    private final AreaMercadoService areaMercadoService;

    public AreaMercadoController(AreaMercadoService areaMercadoService) {
        this.areaMercadoService = areaMercadoService;
    }

    // --- BLOQUE 2: ENDPOINTS DE LECTURA (GET) ---
    /**
     * Lista todas las áreas de mercado.
     * Ruta: GET /api/areas
     */
    @GetMapping
    public ResponseEntity<List<AreaMercado>> listarTodas() {
        return ResponseEntity.ok(areaMercadoService.listarTodas());
    }

    /**
     * Busca un área de mercado por su ID.
     * Ruta: GET /api/areas/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<AreaMercado> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(areaMercadoService.buscarPorId(id));
    }

    // --- BLOQUE 3: ENDPOINTS DE ESCRITURA (POST, PUT, DELETE) ---
    /**
     * Crea una nueva área de mercado.
     * Ruta: POST /api/areas
     */
    @PostMapping
    public ResponseEntity<AreaMercado> crear(@RequestBody AreaMercado area) {
        AreaMercado creada = areaMercadoService.crear(area);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    /**
     * Modifica un área de mercado existente.
     * Ruta: PUT /api/areas/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<AreaMercado> actualizar(@PathVariable Long id, @RequestBody AreaMercado area) {
        return ResponseEntity.ok(areaMercadoService.actualizar(id, area));
    }

    /**
     * Elimina un área de mercado por su ID.
     * Ruta: DELETE /api/areas/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        areaMercadoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}