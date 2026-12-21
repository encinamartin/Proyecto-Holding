package com.holding.holding_backend.service;

import com.holding.holding_backend.dto.LoginRequest;
import com.holding.holding_backend.dto.LoginResponse;
import com.holding.holding_backend.model.Usuario;
import com.holding.holding_backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

// Autentica usuarios y construye la respuesta de sesión sin exponer la contraseña.
@Service
public class AuthService {

    // Inyecta el repositorio polimórfico de usuarios mediante constructor.
    private final UsuarioRepository usuarioRepository;

    public AuthService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Valida credenciales, busca el usuario y retorna el DTO de sesión con su rol.
    public LoginResponse login(LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank() ||
            request.getPassword() == null || request.getPassword().isBlank()) {
            throw new RuntimeException("Debe ingresar usuario y contraseña.");
        }

        Usuario usuario = usuarioRepository.findByUsername(request.getUsername().trim())
                .orElseThrow(() -> new RuntimeException("Usuario o contraseña incorrectos."));

        if (!usuario.getPassword().equals(request.getPassword())) {
            throw new RuntimeException("Usuario o contraseña incorrectos.");
        }

        return new LoginResponse(
                usuario.getIdUsuario(),
                usuario.getUsername(),
                usuario.getNombre(),
                usuario.getDireccion(),
                usuario.getRol()
        );
    }
}