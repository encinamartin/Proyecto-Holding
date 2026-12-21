package com.holding.holding_backend.controller;

import com.holding.holding_backend.model.Pais;
import com.holding.holding_backend.service.PaisService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Expone el API REST de países bajo /api/paises con CORS abierto para clientes web y de escritorio.
@RestController
@RequestMapping("/api/paises")
@CrossOrigin(origins = "*")
public class PaisController {

    // Inyecta el servicio de países para separar la capa HTTP de la lógica de negocio.
    private final PaisService paisService;

    public PaisController(PaisService paisService) {
        this.paisService = paisService;
    }

    // Devuelve el listado completo de países registrados con HTTP 200.
    @GetMapping
    public ResponseEntity<List<Pais>> listarTodos() {
        return ResponseEntity.ok(paisService.listarTodos());
    }

    // Busca y devuelve un país específico identificado por su ID.
    @GetMapping("/{id}")
    public ResponseEntity<Pais> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(paisService.buscarPorId(id));
    }

    // Registra un nuevo país a partir del JSON recibido y responde con HTTP 201.
    @PostMapping
    public ResponseEntity<Pais> crear(@RequestBody Pais pais) {
        Pais creado = paisService.crear(pais);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // Actualiza los datos de un país existente por ID y devuelve el registro modificado.
    @PutMapping("/{id}")
    public ResponseEntity<Pais> actualizar(@PathVariable Long id, @RequestBody Pais pais) {
        return ResponseEntity.ok(paisService.actualizar(id, pais));
    }

    // Elimina un país por ID y responde con HTTP 204 sin cuerpo.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        paisService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}