package com.holding.holding_backend.service;

import com.holding.holding_backend.model.AreaMercado;
import com.holding.holding_backend.repository.AreaMercadoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Coordina las consultas, validaciones de unicidad y transacciones de AreaMercado.
@Service
public class AreaMercadoService {

    // Inyecta el repositorio JPA necesario para acceder a las áreas de mercado.
    private final AreaMercadoRepository areaMercadoRepository;

    public AreaMercadoService(AreaMercadoRepository areaMercadoRepository) {
        this.areaMercadoRepository = areaMercadoRepository;
    }

    // Consulta todas las áreas o busca una por ID lanzando error si no existe.
    public List<AreaMercado> listarTodas() {
        return areaMercadoRepository.findAll();
    }

    public AreaMercado buscarPorId(Long idArea) {
        return areaMercadoRepository.findById(idArea)
                .orElseThrow(() -> new RuntimeException("No se encontró el área de mercado con ID: " + idArea));
    }

    // Crea un área verificando que su nombre no esté duplicado y normalizando textos.
    @Transactional
    public AreaMercado crear(AreaMercado area) {
        if (areaMercadoRepository.existsByNombre(area.getNombre().trim())) {
            throw new RuntimeException("Ya existe un área de mercado con el nombre: " + area.getNombre());
        }
        area.setNombre(area.getNombre().trim());
        area.setDescripcion(area.getDescripcion().trim());
        return areaMercadoRepository.save(area);
    }

    // Actualiza un área existente evitando colisiones de nombre con otros registros.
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

    // Elimina un área de mercado previa verificación de su existencia.
    @Transactional
    public void eliminar(Long idArea) {
        AreaMercado existente = buscarPorId(idArea);
        areaMercadoRepository.delete(existente);
    }
}