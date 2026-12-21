package com.holding.holding_backend.controller;

import com.holding.holding_backend.dto.LoginRequest;
import com.holding.holding_backend.dto.LoginResponse;
import com.holding.holding_backend.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Expone el endpoint de inicio de sesión bajo /api/auth con CORS abierto para clientes externos.
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    // Inyecta el servicio de autenticación para separar la capa HTTP de la verificación de credenciales.
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Valida las credenciales recibidas y devuelve los datos y el rol del usuario con HTTP 200.
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}