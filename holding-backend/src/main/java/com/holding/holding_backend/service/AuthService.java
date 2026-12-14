package com.holding.holding_backend.service;

import com.holding.holding_backend.dto.LoginRequest;
import com.holding.holding_backend.dto.LoginResponse;
import com.holding.holding_backend.model.Usuario;
import com.holding.holding_backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

/**
 * Servicio encargado de gestionar la autenticación y el control de acceso
 * de los usuarios (Administradores, Vendedores y Asesores) del sistema.
 */
@Service // Declara la clase como componente de lógica de negocio gestionado por Spring
public class AuthService {

    // --- BLOQUE 1: INYECCIÓN DE DEPENDENCIAS ---
    private final UsuarioRepository usuarioRepository;

    /**
     * Constructor con inyección de dependencias recomendada por Spring.
     *
     * @param usuarioRepository Repositorio polimórfico de usuarios.
     */
    public AuthService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // --- BLOQUE 2: MÉTODO DE INICIO DE SESIÓN ---
    /**
     * Valida las credenciales ingresadas y construye la respuesta de sesión sin exponer la contraseña.
     *
     * @param request DTO con el username y password enviados desde el cliente Swing.
     * @return LoginResponse con los datos del perfil autenticado.
     * @throws RuntimeException Si el usuario no existe o la contraseña no coincide.
     */
    public LoginResponse login(LoginRequest request) {
        // 1. Validar que los campos no vengan vacíos
        if (request.getUsername() == null || request.getUsername().isBlank() ||
            request.getPassword() == null || request.getPassword().isBlank()) {
            throw new RuntimeException("Debe ingresar usuario y contraseña.");
        }

        // 2. Buscar el usuario en la tabla padre 'usuarios'
        Usuario usuario = usuarioRepository.findByUsername(request.getUsername().trim())
                .orElseThrow(() -> new RuntimeException("Usuario o contraseña incorrectos."));

        // 3. Verificar que la contraseña coincida
        if (!usuario.getPassword().equals(request.getPassword())) {
            throw new RuntimeException("Usuario o contraseña incorrectos.");
        }

        // 4. Retornar DTO limpio con el rol para que Swing abra la vista correspondiente
        return new LoginResponse(
                usuario.getIdUsuario(),
                usuario.getUsername(),
                usuario.getNombre(),
                usuario.getDireccion(),
                usuario.getRol()
        );
    }
}
