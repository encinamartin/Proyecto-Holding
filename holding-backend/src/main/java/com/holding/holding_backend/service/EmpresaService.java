package com.holding.holding_backend.service;

import com.holding.holding_backend.dto.EmpresaRequest;
import com.holding.holding_backend.model.AreaMercado;
import com.holding.holding_backend.model.Empresa;
import com.holding.holding_backend.model.Pais;
import com.holding.holding_backend.repository.AreaMercadoRepository;
import com.holding.holding_backend.repository.EmpresaRepository;
import com.holding.holding_backend.repository.PaisRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Servicio que gestiona las reglas de negocio de las Empresas del Holding,
 * resolviendo su sede principal, sus países de operación y sus áreas de mercado.
 */
@Service
public class EmpresaService {

    // --- BLOQUE 1: INYECCIÓN DE DEPENDENCIAS ---
    private final EmpresaRepository empresaRepository;
    private final PaisRepository paisRepository;
    private final AreaMercadoRepository areaMercadoRepository;

    public EmpresaService(EmpresaRepository empresaRepository,
                          PaisRepository paisRepository,
                          AreaMercadoRepository areaMercadoRepository) {
        this.empresaRepository = empresaRepository;
        this.paisRepository = paisRepository;
        this.areaMercadoRepository = areaMercadoRepository;
    }

    // --- BLOQUE 2: OPERACIONES DE LECTURA ---
    /**
     * Obtiene todas las empresas pertenecientes al Holding.
     *
     * @return Lista completa de empresas.
     */
    public List<Empresa> listarTodas() {
        return empresaRepository.findAll();
    }

    /**
     * Busca una empresa por su identificador primario.
     *
     * @param idEmpresa ID de la empresa.
     * @return Entidad Empresa encontrada.
     */
    public Empresa buscarPorId(Long idEmpresa) {
        return empresaRepository.findById(idEmpresa)
                .orElseThrow(() -> new RuntimeException("No se encontró la empresa con ID: " + idEmpresa));
    }

    // --- BLOQUE 3: ALTA Y ACTUALIZACIÓN CON RESOLUCIÓN DE RELACIONES ---
    /**
     * Da de alta una nueva empresa validando unicidad de nombre, existencia del país sede
     * y asignando al menos un país de operación y un área de mercado.
     *
     * @param request DTO con los datos y listas de IDs seleccionados en Swing.
     * @return Empresa persistida en MySQL.
     */
    @Transactional
    public Empresa crear(EmpresaRequest request) {
        if (empresaRepository.existsByNombre(request.getNombre().trim())) {
            throw new RuntimeException("Ya existe una empresa registrada con el nombre: " + request.getNombre());
        }

        Empresa empresa = new Empresa();
        mapearDatosYRelaciones(empresa, request);
        return empresaRepository.save(empresa);
    }

    /**
     * Actualiza los datos básicos, la sede, los países de operación y las áreas de una empresa.
     *
     * @param idEmpresa ID de la empresa a modificar.
     * @param request   Nuevos datos desde el formulario.
     * @return Empresa actualizada.
     */
    @Transactional
    public Empresa actualizar(Long idEmpresa, EmpresaRequest request) {
        Empresa existente = buscarPorId(idEmpresa);

        if (!existente.getNombre().equalsIgnoreCase(request.getNombre().trim()) &&
            empresaRepository.existsByNombre(request.getNombre().trim())) {
            throw new RuntimeException("Ya existe otra empresa con el nombre: " + request.getNombre());
        }

        mapearDatosYRelaciones(existente, request);
        return empresaRepository.save(existente);
    }

    /**
     * Método auxiliar privado que valida y carga las relaciones N:1 y N:M de una Empresa.
     */
    private void mapearDatosYRelaciones(Empresa empresa, EmpresaRequest request) {
        // 1. Validar que se haya seleccionado una sede, al menos un país de operación y un área
        if (request.getIdPaisSede() == null) {
            throw new RuntimeException("Toda empresa debe tener asignado un país sede.");
        }
        if (request.getIdsPaisesOperacion() == null || request.getIdsPaisesOperacion().isEmpty()) {
            throw new RuntimeException("Debe seleccionar al menos un país de operación.");
        }
        if (request.getIdsAreasMercado() == null || request.getIdsAreasMercado().isEmpty()) {
            throw new RuntimeException("Debe seleccionar al menos un área de mercado.");
        }

        // 2. Buscar el país sede en la base de datos
        Pais paisSede = paisRepository.findById(request.getIdPaisSede())
                .orElseThrow(() -> new RuntimeException("El país sede seleccionado no existe."));

        // 3. Resolver el conjunto de países de operación (tabla intermedia empresa_pais_operacion)
        Set<Pais> paisesOperacion = new HashSet<>(paisRepository.findAllById(request.getIdsPaisesOperacion()));
        if (paisesOperacion.isEmpty()) {
            throw new RuntimeException("Los países de operación indicados no son válidos.");
        }

        // 4. Resolver el conjunto de áreas de mercado (tabla intermedia empresa_area)
        Set<AreaMercado> areas = new HashSet<>(areaMercadoRepository.findAllById(request.getIdsAreasMercado()));
        if (areas.isEmpty()) {
            throw new RuntimeException("Las áreas de mercado indicadas no son válidas.");
        }

        // 5. Asignar atributos y colecciones a la entidad Empresa
        empresa.setNombre(request.getNombre().trim());
        empresa.setFechaEntradaHolding(request.getFechaEntradaHolding());
        empresa.setFacturacionAnual(request.getFacturacionAnual());
        empresa.setCiudadSede(request.getCiudadSede().trim());
        empresa.setPaisSede(paisSede);
        empresa.setPaisesOperacion(paisesOperacion);
        empresa.setAreasMercado(areas);
    }

    // --- BLOQUE 4: BAJA DE EMPRESA ---
    /**
     * Elimina una empresa del Holding por su ID.
     *
     * @param idEmpresa ID de la empresa a eliminar.
     */
    @Transactional
    public void eliminar(Long idEmpresa) {
        Empresa existente = buscarPorId(idEmpresa);
        empresaRepository.delete(existente);
    }
}
