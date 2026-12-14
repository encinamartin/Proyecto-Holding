package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio polimórfico para la clase base {@link Usuario}.
 * Permite autenticar y consultar cualquier usuario (Admin, Vendedor o Asesor) desde la tabla padre.
 */

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // --- BLOQUE 1: CONSULTAS DE AUTENTICACIÓN Y CONTROL DE ACCESO ---

    /**
     * Busca un usuario por su nombre de inicio de sesión (username).
     * Devuelve la instancia concreta (Administrador, Vendedor o Asesor) gracias a la herencia JOINED.
     *
     * @param username Nombre de usuario único.
     * @return Un Optional con el usuario encontrado.
     */
    Optional<Usuario> findByUsername(String username);

    /**
     * Comprueba si un username ya está ocupado antes de dar de alta un nuevo usuario.
     *
     * @param username Nombre de usuario a verificar.
     * @return true si el username ya existe.
     */
    boolean existsByUsername(String username);
}
