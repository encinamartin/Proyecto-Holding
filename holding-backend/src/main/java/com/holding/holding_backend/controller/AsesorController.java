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

// Expone el API REST de asesores y sus asignaciones ternarias con CORS abierto para los clientes.
@RestController
@RequestMapping("/api/asesores")
@CrossOrigin(origins = "*")
public class AsesorController {

    // Inyecta el servicio de asesores para delegar validaciones, altas y consultas.
    private final AsesorService asesorService;

    public AsesorController(AsesorService asesorService) {
        this.asesorService = asesorService;
    }

    // Devuelve todos los asesores registrados con HTTP 200.
    @GetMapping
    public ResponseEntity<List<Asesor>> listarTodos() {
        return ResponseEntity.ok(asesorService.listarTodos());
    }

    // Busca y devuelve un asesor por su ID de usuario.
    @GetMapping("/{id}")
    public ResponseEntity<Asesor> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(asesorService.buscarPorId(id));
    }

    // Crea un nuevo asesor a partir del DTO recibido y responde con HTTP 201.
    @PostMapping
    public ResponseEntity<Asesor> crear(@RequestBody AsesorRequest request) {
        Asesor creado = asesorService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // Actualiza los datos de un asesor existente identificado por ID.
    @PutMapping("/{id}")
    public ResponseEntity<Asesor> actualizar(@PathVariable Long id, @RequestBody AsesorRequest request) {
        return ResponseEntity.ok(asesorService.actualizar(id, request));
    }

    // Elimina un asesor por ID y responde con HTTP 204 sin cuerpo.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        asesorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Lista todas las asignaciones ternarias asesor-empresa-área del holding.
    @GetMapping("/asignaciones")
    public ResponseEntity<List<AsignacionAsesor>> listarTodasLasAsignaciones() {
        return ResponseEntity.ok(asesorService.listarTodasLasAsignaciones());
    }

    // Consulta las asignaciones activas de empresa y área correspondientes a un asesor.
    @GetMapping("/{id}/asignaciones")
    public ResponseEntity<List<AsignacionAsesor>> listarAsignacionesPorAsesor(@PathVariable Long id) {
        return ResponseEntity.ok(asesorService.listarAsignacionesPorAsesor(id));
    }

    // Registra una nueva asignación ternaria asesor-empresa-área y devuelve HTTP 201.
    @PostMapping("/asignaciones")
    public ResponseEntity<AsignacionAsesor> asignarAsesor(@RequestBody AsignacionRequest request) {
        AsignacionAsesor asignacion = asesorService.asignarAsesor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(asignacion);
    }

    // Elimina una asignación ternaria por su ID y responde con HTTP 204.
    @DeleteMapping("/asignaciones/{idAsignacion}")
    public ResponseEntity<Void> eliminarAsignacion(@PathVariable Long idAsignacion) {
        asesorService.eliminarAsignacion(idAsignacion);
        return ResponseEntity.noContent().build();
    }
}