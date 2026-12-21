package com.holding.holding_backend.controller;

import com.holding.holding_backend.dto.EmpresaRequest;
import com.holding.holding_backend.model.Empresa;
import com.holding.holding_backend.service.EmpresaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Expone el API REST de empresas bajo /api/empresas con CORS abierto para los clientes.
@RestController
@RequestMapping("/api/empresas")
@CrossOrigin(origins = "*")
public class EmpresaController {

    // Inyecta el servicio de empresas para delegar validaciones, relaciones y persistencia.
    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    // Devuelve todas las empresas del holding con su sede, países y áreas asociadas.
    @GetMapping
    public ResponseEntity<List<Empresa>> listarTodas() {
        return ResponseEntity.ok(empresaService.listarTodas());
    }

    // Obtiene el detalle de una empresa específica por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<Empresa> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(empresaService.buscarPorId(id));
    }

    // Registra una nueva empresa a partir del DTO recibido y responde con HTTP 201.
    @PostMapping
    public ResponseEntity<Empresa> crear(@RequestBody EmpresaRequest request) {
        Empresa creada = empresaService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // Actualiza datos, sede, países y áreas de una empresa existente por ID.
    @PutMapping("/{id}")
    public ResponseEntity<Empresa> actualizar(@PathVariable Long id, @RequestBody EmpresaRequest request) {
        return ResponseEntity.ok(empresaService.actualizar(id, request));
    }

    // Elimina una empresa por ID y responde con HTTP 204 sin cuerpo.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        empresaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Convierte errores de regla de negocio en HTTP 400 con un JSON de error legible.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarReglaNegocio(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}