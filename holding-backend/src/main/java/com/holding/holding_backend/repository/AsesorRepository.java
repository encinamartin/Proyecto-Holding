package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.Asesor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// Expone operaciones CRUD y consultas derivadas por código profesional para Asesor.
public interface AsesorRepository extends JpaRepository<Asesor, Long> {

    // Busca un asesor por código único y valida si el código ya está en uso.
    Optional<Asesor> findByCodigoAsesor(String codigoAsesor);

    boolean existsByCodigoAsesor(String codigoAsesor);
}