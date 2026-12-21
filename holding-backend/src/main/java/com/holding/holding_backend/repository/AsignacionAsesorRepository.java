package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.AsignacionAsesor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// Expone operaciones CRUD y consultas ternarias para AsignacionAsesor.
public interface AsignacionAsesorRepository extends JpaRepository<AsignacionAsesor, Long> {

    // Lista las asignaciones filtradas por asesor o por empresa mediante sus identificadores.
    List<AsignacionAsesor> findByAsesor_IdUsuario(Long idAsesor);

    List<AsignacionAsesor> findByEmpresa_IdEmpresa(Long idEmpresa);

    // Verifica si ya existe una asignación para la terna asesor, empresa y área de mercado.
    boolean existsByAsesor_IdUsuarioAndEmpresa_IdEmpresaAndAreaMercado_IdArea(
            Long idAsesor, Long idEmpresa, Long idArea);
}