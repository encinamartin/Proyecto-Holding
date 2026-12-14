package com.holding.holding_backend.service;

import com.holding.holding_backend.model.Pais;
import com.holding.holding_backend.repository.PaisRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio que implementa la lógica de negocio para la gestión de Países
 * (tanto sedes principales como territorios de operación del Holding).
 */
@Service
public class PaisService {

    // --- BLOQUE 1: INYECCIÓN DE DEPENDENCIAS ---
    private final PaisRepository paisRepository;

    public PaisService(PaisRepository paisRepository) {
        this.paisRepository = paisRepository;
    }

    // --- BLOQUE 2: OPERACIONES DE LECTURA ---
    /**
     * Lista todos los países registrados en el sistema.
     *
     * @return Lista completa de países.
     */
    public List<Pais> listarTodos() {
        return paisRepository.findAll();
    }

    /**
     * Busca un país específico por su identificador primario.
     *
     * @param idPais ID del país.
     * @return Entidad Pais encontrada.
     * @throws RuntimeException Si el ID no existe.
     */
    public Pais buscarPorId(Long idPais) {
        return paisRepository.findById(idPais)
                .orElseThrow(() -> new RuntimeException("No se encontró el país con ID: " + idPais));
    }

    // --- BLOQUE 3: OPERACIONES DE ESCRITURA (ALTA, MODIFICACIÓN Y BAJA) ---
    /**
     * Registra un nuevo país validando que su nombre no esté duplicado y sus valores sean positivos.
     *
     * @param pais Objeto Pais a guardar.
     * @return El país persistido con su ID generado.
     */
    @Transactional // Asegura atomicidad en la transacción de base de datos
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

    /**
     * Actualiza los datos económicos y demográficos de un país existente.
     *
     * @param idPais          ID del país a modificar.
     * @param paisActualizado Nuevos datos del país.
     * @return El país actualizado.
     */
    @Transactional
    public Pais actualizar(Long idPais, Pais paisActualizado) {
        Pais existente = buscarPorId(idPais);

        // Validar duplicado solo si cambió el nombre respecto al actual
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

    /**
     * Elimina un país por su ID. Si está asociado a empresas, MySQL protegerá la integridad referencial.
     *
     * @param idPais ID del país a eliminar.
     */
    @Transactional
    public void eliminar(Long idPais) {
        Pais existente = buscarPorId(idPais);
        paisRepository.delete(existente);
    }
}