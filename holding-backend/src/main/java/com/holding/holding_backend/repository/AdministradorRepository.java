package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;

// Expone operaciones CRUD y consultas JPA para la entidad Administrador.
public interface AdministradorRepository extends JpaRepository<Administrador, Long> {
}