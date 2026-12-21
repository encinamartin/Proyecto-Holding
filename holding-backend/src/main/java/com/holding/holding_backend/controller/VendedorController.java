package com.holding.holding_backend.controller;

import com.holding.holding_backend.dto.VendedorRequest;
import com.holding.holding_backend.model.Vendedor;
import com.holding.holding_backend.service.VendedorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Expone el API REST de vendedores y su red de captación bajo /api/vendedores con CORS abierto.
@RestController
@RequestMapping("/api/vendedores")
@CrossOrigin(origins = "*")
public class VendedorController {

    // Inyecta el servicio de vendedores para delegar reglas de jerarquía, empresa y persistencia.
    private final VendedorService vendedorService;

    public VendedorController(VendedorService vendedorService) {
        this.vendedorService = vendedorService;
    }

    // Devuelve todos los vendedores registrados en el holding con HTTP 200.
    @GetMapping
    public ResponseEntity<List<Vendedor>> listarTodos() {
        return ResponseEntity.ok(vendedorService.listarTodos());
    }

    // Obtiene el detalle de un vendedor por su ID de usuario.
    @GetMapping("/{id}")
    public ResponseEntity<Vendedor> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vendedorService.buscarPorId(id));
    }

    // Lista los vendedores captados directamente por el vendedor indicado.
    @GetMapping("/{id}/captados")
    public ResponseEntity<List<Vendedor>> listarCaptadosPor(@PathVariable Long id) {
        return ResponseEntity.ok(vendedorService.listarCaptadosPor(id));
    }

    // Registra un nuevo vendedor a partir del DTO recibido y responde con HTTP 201.
    @PostMapping
    public ResponseEntity<Vendedor> crear(@RequestBody VendedorRequest request) {
        Vendedor creado = vendedorService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // Actualiza los datos o la posición jerárquica de un vendedor existente.
    @PutMapping("/{id}")
    public ResponseEntity<Vendedor> actualizar(@PathVariable Long id, @RequestBody VendedorRequest request) {
        return ResponseEntity.ok(vendedorService.actualizar(id, request));
    }

    // Elimina un vendedor por ID y responde con HTTP 204 sin cuerpo.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        vendedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}