package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.Asesor;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;

/**
 * Repositorio JPA para gestionar las operaciones de persistencia de {@link Asesor}.
 */

public interface AsesorRepository extends JpaRepository<Asesor, Long> {

    // --- BLOQUE 1: BÚSQUEDAS POR CÓDIGO PROFESIONAL ---

    /**
     * Busca un asesor por su código identificador único.
     *
     * @param codigoAsesor Código del asesor.
     * @return Un Optional con el asesor encontrado.
     */
    Optional<Asesor> findByCodigoAsesor(String codigoAsesor);

    /**
     * Verifica si ya existe un asesor con el código indicado.
     *
     * @param codigoAsesor Código a validar.
     * @return true si el código ya está en uso.
     */
    boolean existsByCodigoAsesor(String codigoAsesor);
}
