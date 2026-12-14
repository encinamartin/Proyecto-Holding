package com.holding.holding_backend.controller;

import com.holding.holding_backend.dto.VendedorRequest;
import com.holding.holding_backend.model.Vendedor;
import com.holding.holding_backend.service.VendedorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestionar los Vendedores del Holding y su jerarquía piramidal de captaciones.
 */
@RestController
@RequestMapping("/api/vendedores") // Ruta base para gestión de vendedores
@CrossOrigin(origins = "*")
public class VendedorController {

    // --- BLOQUE 1: INYECCIÓN DE DEPENDENCIAS ---
    private final VendedorService vendedorService;

    public VendedorController(VendedorService vendedorService) {
        this.vendedorService = vendedorService;
    }

    // --- BLOQUE 2: ENDPOINTS DE LECTURA Y PIRÁMIDE (GET) ---
    /**
     * Lista todos los vendedores registrados en el Holding.
     * Ruta: GET /api/vendedores
     */
    @GetMapping
    public ResponseEntity<List<Vendedor>> listarTodos() {
        return ResponseEntity.ok(vendedorService.listarTodos());
    }

    /**
     * Obtiene los datos completos de un vendedor por su ID de usuario.
     * Ruta: GET /api/vendedores/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Vendedor> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vendedorService.buscarPorId(id));
    }

    /**
     * Lista los vendedores captados directamente por un vendedor reclutador.
     * Ruta: GET /api/vendedores/{id}/captados
     */
    @GetMapping("/{id}/captados")
    public ResponseEntity<List<Vendedor>> listarCaptadosPor(@PathVariable Long id) {
        return ResponseEntity.ok(vendedorService.listarCaptadosPor(id));
    }

    // --- BLOQUE 3: ENDPOINTS DE ESCRITURA (POST, PUT, DELETE) ---
    /**
     * Registra un nuevo vendedor en el sistema.
     * Ruta: POST /api/vendedores
     */
    @PostMapping
    public ResponseEntity<Vendedor> crear(@RequestBody VendedorRequest request) {
        Vendedor creado = vendedorService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    /**
     * Actualiza los datos o posición jerárquica de un vendedor.
     * Ruta: PUT /api/vendedores/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Vendedor> actualizar(@PathVariable Long id, @RequestBody VendedorRequest request) {
        return ResponseEntity.ok(vendedorService.actualizar(id, request));
    }

    /**
     * Elimina un vendedor por su ID.
     * Ruta: DELETE /api/vendedores/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        vendedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}