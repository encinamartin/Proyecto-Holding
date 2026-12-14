package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.Pais;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio JPA para gestionar las operaciones de persistencia sobre la entidad {@link Pais}.
 */

public interface PaisRepository extends JpaRepository<Pais, Long> {

    // --- BLOQUE 1: CONSULTAS DERIVADAS POR NOMBRE DE MÉTODO ---
    // Spring Data JPA genera automáticamente el SQL correspondiente a partir de la firma del método.

    /**
     * Busca un país por su nombre exacto.
     *
     * @param nombre Nombre del país a buscar.
     * @return Un Optional con el país encontrado o vacío si no existe.
     */
    Optional<Pais> findByNombre(String nombre);

    /**
     * Verifica si ya existe un país registrado con el nombre indicado.
     *
     * @param nombre Nombre a comprobar.
     * @return true si ya existe en la base de datos, false en caso contrario.
     */
    boolean existsByNombre(String nombre);
}
