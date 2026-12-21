package com.holding.holding_backend.controller;

import com.holding.holding_backend.dto.EmpresaRequest;
import com.holding.holding_backend.model.Empresa;
import com.holding.holding_backend.service.EmpresaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para la gestión CRUD de las Empresas pertenecientes al Holding.
 */
@RestController
@RequestMapping("/api/empresas") // Ruta base para gestión de empresas
@CrossOrigin(origins = "*")
public class EmpresaController {

    // --- BLOQUE 1: INYECCIÓN DE DEPENDENCIAS ---
    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    // --- BLOQUE 2: ENDPOINTS DE LECTURA (GET) ---
    /**
     * Lista todas las empresas del Holding con su sede, países de operación y áreas.
     * Ruta: GET /api/empresas
     */
    @GetMapping
    public ResponseEntity<List<Empresa>> listarTodas() {
        return ResponseEntity.ok(empresaService.listarTodas());
    }

    /**
     * Obtiene el detalle de una empresa por su ID.
     * Ruta: GET /api/empresas/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Empresa> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(empresaService.buscarPorId(id));
    }

    // --- BLOQUE 3: ENDPOINTS DE ESCRITURA (POST, PUT, DELETE) ---
    /**
     * Registra una nueva empresa en el Holding.
     * Ruta: POST /api/empresas
     */
    @PostMapping
    public ResponseEntity<Empresa> crear(@RequestBody EmpresaRequest request) {
        Empresa creada = empresaService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    /**
     * Actualiza los datos, sede, países de operación y áreas de una empresa existente.
     * Ruta: PUT /api/empresas/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Empresa> actualizar(@PathVariable Long id, @RequestBody EmpresaRequest request) {
        return ResponseEntity.ok(empresaService.actualizar(id, request));
    }

    /**
     * Elimina una empresa por su ID.
     * Ruta: DELETE /api/empresas/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        empresaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // --- BLOQUE 4: MANEJO DE REGLAS DE NEGOCIO ---
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarReglaNegocio(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}