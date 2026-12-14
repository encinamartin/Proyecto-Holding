package com.holding.holding_backend.controller;

import com.holding.holding_backend.dto.AsesorRequest;
import com.holding.holding_backend.dto.AsignacionRequest;
import com.holding.holding_backend.model.Asesor;
import com.holding.holding_backend.model.AsignacionAsesor;
import com.holding.holding_backend.service.AsesorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestionar los Asesores del Holding y sus asignaciones ternarias
 * hacia empresas y áreas de mercado.
 */
@RestController
@RequestMapping("/api/asesores") // Ruta base para asesores y sus asignaciones
@CrossOrigin(origins = "*")
public class AsesorController {

    // --- BLOQUE 1: INYECCIÓN DE DEPENDENCIAS ---
    private final AsesorService asesorService;

    public AsesorController(AsesorService asesorService) {
        this.asesorService = asesorService;
    }

    // --- BLOQUE 2: ENDPOINTS CRUD DE ASESORES ---
    /**
     * Lista todos los asesores registrados.
     * Ruta: GET /api/asesores
     */
    @GetMapping
    public ResponseEntity<List<Asesor>> listarTodos() {
        return ResponseEntity.ok(asesorService.listarTodos());
    }

    /**
     * Obtiene un asesor por su ID de usuario.
     * Ruta: GET /api/asesores/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Asesor> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(asesorService.buscarPorId(id));
    }

    /**
     * Registra un nuevo asesor en el Holding.
     * Ruta: POST /api/asesores
     */
    @PostMapping
    public ResponseEntity<Asesor> crear(@RequestBody AsesorRequest request) {
        Asesor creado = asesorService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    /**
     * Actualiza los datos de un asesor existente.
     * Ruta: PUT /api/asesores/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Asesor> actualizar(@PathVariable Long id, @RequestBody AsesorRequest request) {
        return ResponseEntity.ok(asesorService.actualizar(id, request));
    }

    /**
     * Elimina un asesor por su ID.
     * Ruta: DELETE /api/asesores/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        asesorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // --- BLOQUE 3: ENDPOINTS DE ASIGNACIONES TERNARIAS (ASESOR - EMPRESA - ÁREA) ---
    /**
     * Lista todas las asignaciones asesor-empresa-área del Holding.
     * Ruta: GET /api/asesores/asignaciones
     */
    @GetMapping("/asignaciones")
    public ResponseEntity<List<AsignacionAsesor>> listarTodasLasAsignaciones() {
        return ResponseEntity.ok(asesorService.listarTodasLasAsignaciones());
    }

    /**
     * Lista las empresas y áreas de mercado asignadas a un asesor específico.
     * Ruta: GET /api/asesores/{id}/asignaciones
     */
    @GetMapping("/{id}/asignaciones")
    public ResponseEntity<List<AsignacionAsesor>> listarAsignacionesPorAsesor(@PathVariable Long id) {
        return ResponseEntity.ok(asesorService.listarAsignacionesPorAsesor(id));
    }

    /**
     * Crea una nueva asignación ternaria entre un Asesor, una Empresa y un Área de Mercado.
     * Ruta: POST /api/asesores/asignaciones
     */
    @PostMapping("/asignaciones")
    public ResponseEntity<AsignacionAsesor> asignarAsesor(@RequestBody AsignacionRequest request) {
        AsignacionAsesor asignacion = asesorService.asignarAsesor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(asignacion);
    }

    /**
     * Elimina una asignación ternaria por su ID.
     * Ruta: DELETE /api/asesores/asignaciones/{idAsignacion}
     */
    @DeleteMapping("/asignaciones/{idAsignacion}")
    public ResponseEntity<Void> eliminarAsignacion(@PathVariable Long idAsignacion) {
        asesorService.eliminarAsignacion(idAsignacion);
        return ResponseEntity.noContent().build();
    }
}