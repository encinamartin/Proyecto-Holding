package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA específico para gestionar usuarios con perfil {@link Administrador}.
 */

public interface AdministradorRepository extends JpaRepository<Administrador, Long> {
    // Hereda automáticamente save(), findAll(), findById(), deleteById() y count() de JpaRepository.
}
