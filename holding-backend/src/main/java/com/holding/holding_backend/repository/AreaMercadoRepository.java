package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.AreaMercado;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;

/**
 * Repositorio JPA para gestionar las operaciones CRUD sobre la entidad {@link AreaMercado}.
 */

public interface AreaMercadoRepository extends JpaRepository<AreaMercado, Long> {

    // --- BLOQUE 1: CONSULTAS DE BÚSQUEDA Y VALIDACIÓN ---

    /**
     * Busca un área de mercado por su nombre único.
     *
     * @param nombre Nombre del área de mercado.
     * @return Un Optional con el área encontrada.
     */
    Optional<AreaMercado> findByNombre(String nombre);

    /**
     * Comprueba si ya existe un área de mercado con el mismo nombre.
     *
     * @param nombre Nombre a validar.
     * @return true si ya existe, false en caso contrario.
     */
    boolean existsByNombre(String nombre);
}
