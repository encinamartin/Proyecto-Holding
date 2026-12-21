package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.Pais;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// Expone operaciones CRUD y consultas derivadas por nombre para Pais.
public interface PaisRepository extends JpaRepository<Pais, Long> {

    // Busca un país por nombre exacto y valida si ya existe registrado.
    Optional<Pais> findByNombre(String nombre);

    boolean existsByNombre(String nombre);
}