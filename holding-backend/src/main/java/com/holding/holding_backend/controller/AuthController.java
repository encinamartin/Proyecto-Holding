package com.holding.holding_backend.controller;

import com.holding.holding_backend.dto.LoginRequest;
import com.holding.holding_backend.dto.LoginResponse;
import com.holding.holding_backend.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST encargado de exponer el endpoint de autenticación del sistema.
 */
@RestController // Indica que esta clase responde peticiones HTTP directamente con objetos JSON
@RequestMapping("/api/auth") // Ruta base para todas las operaciones de autenticación
@CrossOrigin(origins = "*") // Permite conexiones desde clientes externos en la red local
public class AuthController {

    // --- BLOQUE 1: INYECCIÓN DEL SERVICIO DE AUTENTICACIÓN ---
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // --- BLOQUE 2: ENDPOINT DE LOGIN ---
    /**
     * Procesa la solicitud de inicio de sesión enviada por el cliente Swing.
     * Ruta: POST http://<IP_PC2>:8080/api/auth/login
     *
     * @param request Credenciales ingresadas (username y password).
     * @return ResponseEntity 200 OK con los datos del usuario autenticado y su rol.
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
