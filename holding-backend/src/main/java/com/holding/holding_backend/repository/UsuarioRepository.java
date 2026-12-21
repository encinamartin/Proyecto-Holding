package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// Expone operaciones CRUD y consultas polimórficas por username para Usuario.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Busca un usuario por username y comprueba si ya existe antes de registrar una cuenta.
    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);
}