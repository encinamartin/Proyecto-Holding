package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.AsignacionAsesor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio JPA para gestionar las asignaciones ternarias ({@link AsignacionAsesor})
 * entre un Asesor, una Empresa y un Área de Mercado.
 */

public interface AsignacionAsesorRepository extends JpaRepository<AsignacionAsesor, Long> {

    // --- BLOQUE 1: CONSULTAS FILTRADAS POR ACTOR DE LA RELACIÓN TERNARIA ---

    /**
     * Obtiene todas las empresas y áreas en las que trabaja un asesor específico.
     * (Útil para la vista personal del perfil Asesor).
     *
     * @param idAsesor ID de usuario del asesor.
     * @return Lista de asignaciones del asesor.
     */
    List<AsignacionAsesor> findByAsesor_IdUsuario(Long idAsesor);

    /**
     * Obtiene todos los asesores y áreas asignados a una empresa concreta.
     *
     * @param idEmpresa ID de la empresa.
     * @return Lista de asignaciones de la empresa.
     */
    List<AsignacionAsesor> findByEmpresa_IdEmpresa(Long idEmpresa);

    // --- BLOQUE 2: VALIDACIÓN DE UNICIDAD TERNARIA ---

    /**
     * Comprueba si ya existe una asignación exacta para la terna (Asesor, Empresa, Área).
     *
     * @param idAsesor  ID del asesor.
     * @param idEmpresa ID de la empresa.
     * @param idArea    ID del área de mercado.
     * @return true si la combinación ya está registrada.
     */
    boolean existsByAsesor_IdUsuarioAndEmpresa_IdEmpresaAndAreaMercado_IdArea(
            Long idAsesor, Long idEmpresa, Long idArea);
}
