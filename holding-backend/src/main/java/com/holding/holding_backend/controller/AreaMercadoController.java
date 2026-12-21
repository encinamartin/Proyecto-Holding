package com.holding.holding_backend.controller;

import com.holding.holding_backend.model.AreaMercado;
import com.holding.holding_backend.service.AreaMercadoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Expone los endpoints REST de áreas de mercado habilitando CORS para cualquier origen.
@RestController
@RequestMapping("/api/areas")
@CrossOrigin(origins = "*")
public class AreaMercadoController {

    // Guarda e inyecta el servicio que resuelve la lógica de áreas de mercado.
    private final AreaMercadoService areaMercadoService;

    public AreaMercadoController(AreaMercadoService areaMercadoService) {
        this.areaMercadoService = areaMercadoService;
    }

    // Devuelve el listado completo de áreas de mercado.
    @GetMapping
    public ResponseEntity<List<AreaMercado>> listarTodas() {
        return ResponseEntity.ok(areaMercadoService.listarTodas());
    }

    // Busca y devuelve un área de mercado por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<AreaMercado> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(areaMercadoService.buscarPorId(id));
    }

    // Crea un área de mercado y responde con estado 201 Created.
    @PostMapping
    public ResponseEntity<AreaMercado> crear(@RequestBody AreaMercado area) {
        AreaMercado creada = areaMercadoService.crear(area);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // Actualiza los datos de un área de mercado existente.
    @PutMapping("/{id}")
    public ResponseEntity<AreaMercado> actualizar(@PathVariable Long id, @RequestBody AreaMercado area) {
        return ResponseEntity.ok(areaMercadoService.actualizar(id, area));
    }

    // Elimina un área de mercado por ID y responde sin contenido.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        areaMercadoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}