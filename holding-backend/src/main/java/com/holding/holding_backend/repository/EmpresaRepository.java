package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.Empresa;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// Expone operaciones CRUD, validación por nombre y consulta por país sede para Empresa.
public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    // Busca una empresa por nombre exacto y comprueba si ya existe registrada.
    Optional<Empresa> findByNombre(String nombre);

    boolean existsByNombre(String nombre);

    // Lista todas las empresas cuya sede principal pertenece al país indicado.
    List<Empresa> findByPaisSede_IdPais(Long idPais);
}