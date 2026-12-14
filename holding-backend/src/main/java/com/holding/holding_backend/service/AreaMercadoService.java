package com.holding.holding_backend.service;

import com.holding.holding_backend.model.AreaMercado;
import com.holding.holding_backend.repository.AreaMercadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio que gestiona las reglas de negocio de las Áreas de Mercado del Holding.
 */
@Service
public class AreaMercadoService {

    // --- BLOQUE 1: INYECCIÓN DE DEPENDENCIAS ---
    private final AreaMercadoRepository areaMercadoRepository;

    public AreaMercadoService(AreaMercadoRepository areaMercadoRepository) {
        this.areaMercadoRepository = areaMercadoRepository;
    }

    // --- BLOQUE 2: OPERACIONES DE CONSULTA ---
    /**
     * Obtiene todas las áreas de mercado registradas.
     *
     * @return Lista de áreas de mercado.
     */
    public List<AreaMercado> listarTodas() {
        return areaMercadoRepository.findAll();
    }

    /**
     * Busca un área de mercado por su ID.
     *
     * @param idArea Identificador del área.
     * @return Entidad AreaMercado encontrada.
     */
    public AreaMercado buscarPorId(Long idArea) {
        return areaMercadoRepository.findById(idArea)
                .orElseThrow(() -> new RuntimeException("No se encontró el área de mercado con ID: " + idArea));
    }

    // --- BLOQUE 3: OPERACIONES DE CREACIÓN, ACTUALIZACIÓN Y ELIMINACIÓN ---
    /**
     * Crea una nueva área de mercado verificando que el nombre sea único.
     *
     * @param area Datos del área de mercado.
     * @return Entidad persistida.
     */
    @Transactional
    public AreaMercado crear(AreaMercado area) {
        if (areaMercadoRepository.existsByNombre(area.getNombre().trim())) {
            throw new RuntimeException("Ya existe un área de mercado con el nombre: " + area.getNombre());
        }
        area.setNombre(area.getNombre().trim());
        area.setDescripcion(area.getDescripcion().trim());
        return areaMercadoRepository.save(area);
    }

    /**
     * Modifica el nombre o descripción de un área de mercado existente.
     *
     * @param idArea          ID del área a modificar.
     * @param areaActualizada Nuevos valores.
     * @return Área actualizada.
     */
    @Transactional
    public AreaMercado actualizar(Long idArea, AreaMercado areaActualizada) {
        AreaMercado existente = buscarPorId(idArea);

        if (!existente.getNombre().equalsIgnoreCase(areaActualizada.getNombre().trim()) &&
            areaMercadoRepository.existsByNombre(areaActualizada.getNombre().trim())) {
            throw new RuntimeException("Ya existe otra área de mercado con el nombre: " + areaActualizada.getNombre());
        }

        existente.setNombre(areaActualizada.getNombre().trim());
        existente.setDescripcion(areaActualizada.getDescripcion().trim());
        return areaMercadoRepository.save(existente);
    }

    /**
     * Elimina un área de mercado por su ID.
     *
     * @param idArea ID del área a eliminar.
     */
    @Transactional
    public void eliminar(Long idArea) {
        AreaMercado existente = buscarPorId(idArea);
        areaMercadoRepository.delete(existente);
    }
}
