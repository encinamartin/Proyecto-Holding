package com.holding.holding_backend.service;

import com.holding.holding_backend.model.Pais;
import com.holding.holding_backend.repository.PaisRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Coordina consultas, validaciones demográficas/económicas y transacciones de Pais.
@Service
public class PaisService {

    // Inyecta el repositorio JPA de países mediante constructor.
    private final PaisRepository paisRepository;

    public PaisService(PaisRepository paisRepository) {
        this.paisRepository = paisRepository;
    }

    // Lista todos los países o recupera uno por ID lanzando error si no existe.
    public List<Pais> listarTodos() {
        return paisRepository.findAll();
    }

    public Pais buscarPorId(Long idPais) {
        return paisRepository.findById(idPais)
                .orElseThrow(() -> new RuntimeException("No se encontró el país con ID: " + idPais));
    }

    // Registra un país validando unicidad de nombre, PIB no negativo y población positiva.
    @Transactional
    public Pais crear(Pais pais) {
        if (paisRepository.existsByNombre(pais.getNombre().trim())) {
            throw new RuntimeException("Ya existe un país registrado con el nombre: " + pais.getNombre());
        }
        if (pais.getPib() == null || pais.getPib() < 0) {
            throw new RuntimeException("El PIB debe ser un valor numérico válido.");
        }
        if (pais.getNumeroHabitantes() == null || pais.getNumeroHabitantes() <= 0) {
            throw new RuntimeException("El número de habitantes debe ser mayor a cero.");
        }
        pais.setNombre(pais.getNombre().trim());
        return paisRepository.save(pais);
    }

    // Actualiza datos de un país existente evitando duplicar el nombre con otro registro.
    @Transactional
    public Pais actualizar(Long idPais, Pais paisActualizado) {
        Pais existente = buscarPorId(idPais);

        if (!existente.getNombre().equalsIgnoreCase(paisActualizado.getNombre().trim()) &&
            paisRepository.existsByNombre(paisActualizado.getNombre().trim())) {
            throw new RuntimeException("Ya existe otro país con el nombre: " + paisActualizado.getNombre());
        }

        existente.setNombre(paisActualizado.getNombre().trim());
        existente.setPib(paisActualizado.getPib());
        existente.setNumeroHabitantes(paisActualizado.getNumeroHabitantes());
        existente.setCapital(paisActualizado.getCapital().trim());

        return paisRepository.save(existente);
    }

    // Elimina un país existente respetando las restricciones de integridad en la BD.
    @Transactional
    public void eliminar(Long idPais) {
        Pais existente = buscarPorId(idPais);
        paisRepository.delete(existente);
    }
}