package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.AreaMercado;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// Expone operaciones CRUD y consultas derivadas por nombre para AreaMercado.
public interface AreaMercadoRepository extends JpaRepository<AreaMercado, Long> {

    // Busca un área de mercado por nombre y valida si ya existe para evitar duplicados.
    Optional<AreaMercado> findByNombre(String nombre);

    boolean existsByNombre(String nombre);
}