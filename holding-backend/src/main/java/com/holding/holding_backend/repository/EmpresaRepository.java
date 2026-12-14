package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para gestionar la persistencia y consultas sobre {@link Empresa}.
 */

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    // --- BLOQUE 1: BÚSQUEDAS POR IDENTIDAD Y VALIDACIÓN DE UNICIDAD ---

    /**
     * Busca una empresa por su nombre comercial exacto.
     *
     * @param nombre Nombre de la empresa.
     * @return Un Optional con la empresa encontrada.
     */
    Optional<Empresa> findByNombre(String nombre);

    /**
     * Verifica si ya existe una empresa registrada con ese nombre.
     *
     * @param nombre Nombre comercial a comprobar.
     * @return true si ya existe en la tabla 'empresas'.
     */
    boolean existsByNombre(String nombre);

    // --- BLOQUE 2: CONSULTAS RELACIONALES ---

    /**
     * Lista todas las empresas cuya sede principal se encuentra en un país determinado.
     *
     * @param idPais Identificador del país sede.
     * @return Lista de empresas con sede en dicho país.
     */
    List<Empresa> findByPaisSede_IdPais(Long idPais);
}
