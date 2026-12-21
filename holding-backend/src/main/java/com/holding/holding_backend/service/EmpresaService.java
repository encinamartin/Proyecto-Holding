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
     * @param request DTO con los datos y listas de IDs seleccionados.
     * @return Empresa persistida en MySQL.
     */
    @Transactional
    public Empresa crear(EmpresaRequest request) {
        String nombreNormalizado = normalizarTextoObligatorio(request.getNombre(), "El nombre de la empresa es obligatorio.");

        if (empresaRepository.existsByNombre(nombreNormalizado)) {
            throw new IllegalArgumentException("Ya existe una empresa registrada con el nombre: " + nombreNormalizado);
        }

        Empresa empresa = new Empresa();
        mapearDatosYRelaciones(empresa, request, nombreNormalizado);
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
        String nombreNormalizado = normalizarTextoObligatorio(request.getNombre(), "El nombre de la empresa es obligatorio.");

        if (!existente.getNombre().equalsIgnoreCase(nombreNormalizado) &&
            empresaRepository.existsByNombre(nombreNormalizado)) {
            throw new IllegalArgumentException("Ya existe otra empresa con el nombre: " + nombreNormalizado);
        }

        mapearDatosYRelaciones(existente, request, nombreNormalizado);
        return empresaRepository.save(existente);
    }

    /**
     * Método auxiliar privado que valida y carga las relaciones N:1 y N:M de una Empresa.
     */
    private void mapearDatosYRelaciones(Empresa empresa, EmpresaRequest request, String nombreNormalizado) {
        // 1. Validar campos obligatorios y relaciones mínimas
        if (request.getIdPaisSede() == null) {
            throw new IllegalArgumentException("Toda empresa debe tener asignado un país sede.");
        }
        String ciudadSedeNormalizada = normalizarTextoObligatorio(
                request.getCiudadSede(),
                "Debe indicar la ciudad donde se localiza la sede."
        );
        if (request.getIdsPaisesOperacion() == null || request.getIdsPaisesOperacion().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar al menos un país de operación.");
        }
        if (request.getIdsAreasMercado() == null || request.getIdsAreasMercado().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar al menos un área de mercado.");
        }

        // 2. Buscar el país sede en la base de datos
        Pais paisSede = paisRepository.findById(request.getIdPaisSede())
                .orElseThrow(() -> new IllegalArgumentException("El país sede seleccionado no existe."));

        // 3. Resolver el conjunto de países de operación (tabla intermedia empresa_pais_operacion)
        Set<Long> idsPaisesUnicos = new HashSet<>(request.getIdsPaisesOperacion());
        List<Pais> paisesEncontrados = paisRepository.findAllById(idsPaisesUnicos);
        if (paisesEncontrados.size() != idsPaisesUnicos.size()) {
            throw new IllegalArgumentException("Uno o más países de operación indicados no existen.");
        }
        Set<Pais> paisesOperacion = new HashSet<>(paisesEncontrados);

        // 4. Resolver el conjunto de áreas de mercado (tabla intermedia empresa_area)
        Set<Long> idsAreasUnicas = new HashSet<>(request.getIdsAreasMercado());
        List<AreaMercado> areasEncontradas = areaMercadoRepository.findAllById(idsAreasUnicas);
        if (areasEncontradas.size() != idsAreasUnicas.size()) {
            throw new IllegalArgumentException("Una o más áreas de mercado indicadas no existen.");
        }
        Set<AreaMercado> areas = new HashSet<>(areasEncontradas);

        // 5. Asignar atributos y colecciones a la entidad Empresa
        empresa.setNombre(nombreNormalizado);
        empresa.setFechaEntradaHolding(request.getFechaEntradaHolding());
        empresa.setFacturacionAnual(request.getFacturacionAnual());
        empresa.setCiudadSede(ciudadSedeNormalizada);
        empresa.setPaisSede(paisSede);
        empresa.setPaisesOperacion(paisesOperacion);
        empresa.setAreasMercado(areas);
    }

    private String normalizarTextoObligatorio(String valor, String mensajeError) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        return valor.trim();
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