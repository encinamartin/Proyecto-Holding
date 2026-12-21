package com.holding.holding_backend.service;

import com.holding.holding_backend.dto.EmpresaRequest;
import com.holding.holding_backend.model.AreaMercado;
import com.holding.holding_backend.model.Empresa;
import com.holding.holding_backend.model.Pais;
import com.holding.holding_backend.repository.AreaMercadoRepository;
import com.holding.holding_backend.repository.EmpresaRepository;
import com.holding.holding_backend.repository.PaisRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Coordina el ciclo de vida, validaciones y relaciones geográficas/sectoriales de Empresa.
@Service
public class EmpresaService {

    // Inyecta los repositorios de empresas, países y áreas de mercado.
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

    // Consulta todas las empresas o recupera una por ID lanzando error si no existe.
    public List<Empresa> listarTodas() {
        return empresaRepository.findAll();
    }

    public Empresa buscarPorId(Long idEmpresa) {
        return empresaRepository.findById(idEmpresa)
                .orElseThrow(() -> new RuntimeException("No se encontró la empresa con ID: " + idEmpresa));
    }

    // Crea o actualiza una empresa validando nombre único y delegando el mapeo de relaciones.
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

    // Valida campos mínimos, resuelve sede y conjuntos N:M y asigna los datos a la entidad.
    private void mapearDatosYRelaciones(Empresa empresa, EmpresaRequest request, String nombreNormalizado) {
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

        Pais paisSede = paisRepository.findById(request.getIdPaisSede())
                .orElseThrow(() -> new IllegalArgumentException("El país sede seleccionado no existe."));

        Set<Long> idsPaisesUnicos = new HashSet<>(request.getIdsPaisesOperacion());
        List<Pais> paisesEncontrados = paisRepository.findAllById(idsPaisesUnicos);
        if (paisesEncontrados.size() != idsPaisesUnicos.size()) {
            throw new IllegalArgumentException("Uno o más países de operación indicados no existen.");
        }
        Set<Pais> paisesOperacion = new HashSet<>(paisesEncontrados);

        Set<Long> idsAreasUnicas = new HashSet<>(request.getIdsAreasMercado());
        List<AreaMercado> areasEncontradas = areaMercadoRepository.findAllById(idsAreasUnicas);
        if (areasEncontradas.size() != idsAreasUnicas.size()) {
            throw new IllegalArgumentException("Una o más áreas de mercado indicadas no existen.");
        }
        Set<AreaMercado> areas = new HashSet<>(areasEncontradas);

        empresa.setNombre(nombreNormalizado);
        empresa.setFechaEntradaHolding(request.getFechaEntradaHolding());
        empresa.setFacturacionAnual(request.getFacturacionAnual());
        empresa.setCiudadSede(ciudadSedeNormalizada);
        empresa.setPaisSede(paisSede);
        empresa.setPaisesOperacion(paisesOperacion);
        empresa.setAreasMercado(areas);
    }

    // Valida que un texto obligatorio no esté vacío y recorta espacios laterales.
    private String normalizarTextoObligatorio(String valor, String mensajeError) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        return valor.trim();
    }

    // Elimina una empresa existente por su identificador.
    @Transactional
    public void eliminar(Long idEmpresa) {
        Empresa existente = buscarPorId(idEmpresa);
        empresaRepository.delete(existente);
    }
}