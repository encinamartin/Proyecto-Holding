package com.holding.holding_backend.service;

import com.holding.holding_backend.dto.AsesorRequest;
import com.holding.holding_backend.dto.AsignacionRequest;
import com.holding.holding_backend.model.AreaMercado;
import com.holding.holding_backend.model.Asesor;
import com.holding.holding_backend.model.AsignacionAsesor;
import com.holding.holding_backend.model.Empresa;
import com.holding.holding_backend.repository.AreaMercadoRepository;
import com.holding.holding_backend.repository.AsesorRepository;
import com.holding.holding_backend.repository.AsignacionAsesorRepository;
import com.holding.holding_backend.repository.EmpresaRepository;
import com.holding.holding_backend.repository.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Gestiona el CRUD de asesores y las asignaciones ternarias asesor-empresa-área.
@Service
public class AsesorService {

    // Inyecta los repositorios necesarios para asesores, usuarios, empresas, áreas y asignaciones.
    private final AsesorRepository asesorRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmpresaRepository empresaRepository;
    private final AreaMercadoRepository areaMercadoRepository;
    private final AsignacionAsesorRepository asignacionRepository;

    public AsesorService(AsesorRepository asesorRepository,
                         UsuarioRepository usuarioRepository,
                         EmpresaRepository empresaRepository,
                         AreaMercadoRepository areaMercadoRepository,
                         AsignacionAsesorRepository asignacionRepository) {
        this.asesorRepository = asesorRepository;
        this.usuarioRepository = usuarioRepository;
        this.empresaRepository = empresaRepository;
        this.areaMercadoRepository = areaMercadoRepository;
        this.asignacionRepository = asignacionRepository;
    }

    // Consulta todos los asesores o recupera uno por ID lanzando error si no existe.
    public List<Asesor> listarTodos() {
        return asesorRepository.findAll();
    }

    public Asesor buscarPorId(Long idAsesor) {
        return asesorRepository.findById(idAsesor)
                .orElseThrow(() -> new RuntimeException("No se encontró el asesor con ID: " + idAsesor));
    }

    // Crea un asesor validando que username y código profesional no estén duplicados.
    @Transactional
    public Asesor crear(AsesorRequest request) {
        if (usuarioRepository.existsByUsername(request.getUsername().trim())) {
            throw new RuntimeException("El nombre de usuario ya está en uso: " + request.getUsername());
        }
        if (asesorRepository.existsByCodigoAsesor(request.getCodigoAsesor().trim())) {
            throw new RuntimeException("El código de asesor ya existe: " + request.getCodigoAsesor());
        }

        Asesor asesor = new Asesor(
                request.getUsername().trim(),
                request.getPassword(),
                request.getNombre().trim(),
                request.getDireccion().trim(),
                request.getCodigoAsesor().trim(),
                request.getTitulacion().trim()
        );

        return asesorRepository.save(asesor);
    }

    // Actualiza un asesor verificando unicidad y conservando la contraseña si llega vacía.
    @Transactional
    public Asesor actualizar(Long idAsesor, AsesorRequest request) {
        Asesor existente = buscarPorId(idAsesor);

        if (!existente.getUsername().equalsIgnoreCase(request.getUsername().trim()) &&
            usuarioRepository.existsByUsername(request.getUsername().trim())) {
            throw new RuntimeException("El nombre de usuario ya está ocupado: " + request.getUsername());
        }
        if (!existente.getCodigoAsesor().equalsIgnoreCase(request.getCodigoAsesor().trim()) &&
            asesorRepository.existsByCodigoAsesor(request.getCodigoAsesor().trim())) {
            throw new RuntimeException("El código de asesor ya está en uso: " + request.getCodigoAsesor());
        }

        existente.setUsername(request.getUsername().trim());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            existente.setPassword(request.getPassword());
        }
        existente.setNombre(request.getNombre().trim());
        existente.setDireccion(request.getDireccion().trim());
        existente.setCodigoAsesor(request.getCodigoAsesor().trim());
        existente.setTitulacion(request.getTitulacion().trim());

        return asesorRepository.save(existente);
    }

    // Elimina un asesor existente por su identificador.
    @Transactional
    public void eliminar(Long idAsesor) {
        Asesor existente = buscarPorId(idAsesor);
        asesorRepository.delete(existente);
    }

    // Lista todas las asignaciones o las correspondientes a un asesor específico.
    public List<AsignacionAsesor> listarTodasLasAsignaciones() {
        return asignacionRepository.findAll();
    }

    public List<AsignacionAsesor> listarAsignacionesPorAsesor(Long idAsesor) {
        return asignacionRepository.findByAsesor_IdUsuario(idAsesor);
    }

    // Registra una asignación ternaria validando existencia, cobertura del área y no duplicación.
    @Transactional
    public AsignacionAsesor asignarAsesor(AsignacionRequest request) {
        if (request.getFechaInicio() == null) {
            throw new RuntimeException("Debe indicar la fecha de inicio de la asesoría.");
        }

        Asesor asesor = buscarPorId(request.getIdAsesor());
        Empresa empresa = empresaRepository.findById(request.getIdEmpresa())
                .orElseThrow(() -> new RuntimeException("La empresa seleccionada no existe."));
        AreaMercado area = areaMercadoRepository.findById(request.getIdArea())
                .orElseThrow(() -> new RuntimeException("El área de mercado seleccionada no existe."));

        boolean empresaCubreArea = empresa.getAreasMercado().stream()
                .anyMatch(a -> a.getIdArea().equals(area.getIdArea()));
        if (!empresaCubreArea) {
            throw new RuntimeException("La empresa '" + empresa.getNombre() +
                    "' no opera actualmente en el área '" + area.getNombre() + "'.");
        }

        if (asignacionRepository.existsByAsesor_IdUsuarioAndEmpresa_IdEmpresaAndAreaMercado_IdArea(
                asesor.getIdUsuario(), empresa.getIdEmpresa(), area.getIdArea())) {
            throw new RuntimeException("Este asesor ya está asignado a esa empresa y área de mercado.");
        }

        AsignacionAsesor asignacion = new AsignacionAsesor(asesor, empresa, area, request.getFechaInicio());
        return asignacionRepository.save(asignacion);
    }

    // Elimina una asignación ternaria previa verificación de su existencia.
    @Transactional
    public void eliminarAsignacion(Long idAsignacion) {
        AsignacionAsesor asignacion = asignacionRepository.findById(idAsignacion)
                .orElseThrow(() -> new RuntimeException("No se encontró la asignación con ID: " + idAsignacion));
        asignacionRepository.delete(asignacion);
    }
}