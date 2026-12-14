package com.holding.holding_backend.service;

import com.holding.holding_backend.dto.VendedorRequest;
import com.holding.holding_backend.model.Empresa;
import com.holding.holding_backend.model.Vendedor;
import com.holding.holding_backend.repository.EmpresaRepository;
import com.holding.holding_backend.repository.UsuarioRepository;
import com.holding.holding_backend.repository.VendedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio que gestiona las reglas de negocio de los Vendedores del Holding,
 * su afiliación a una única empresa y la integridad de la pirámide de captaciones.
 */
@Service
public class VendedorService {

    // --- BLOQUE 1: INYECCIÓN DE DEPENDENCIAS ---
    private final VendedorRepository vendedorRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmpresaRepository empresaRepository;

    public VendedorService(VendedorRepository vendedorRepository,
                           UsuarioRepository usuarioRepository,
                           EmpresaRepository empresaRepository) {
        this.vendedorRepository = vendedorRepository;
        this.usuarioRepository = usuarioRepository;
        this.empresaRepository = empresaRepository;
    }

    // --- BLOQUE 2: CONSULTAS DE LISTADO, EMPRESA Y PIRÁMIDE ---
    /**
     * Lista todos los vendedores registrados en el Holding.
     */
    public List<Vendedor> listarTodos() {
        return vendedorRepository.findAll();
    }

    /**
     * Busca un vendedor específico por su ID de usuario.
     */
    public Vendedor buscarPorId(Long idVendedor) {
        return vendedorRepository.findById(idVendedor)
                .orElseThrow(() -> new RuntimeException("No se encontró el vendedor con ID: " + idVendedor));
    }

    /**
     * Obtiene todos los vendedores captados directamente por un reclutador dado.
     * Utilizado en la vista del perfil Vendedor para ver su equipo subordinado.
     *
     * @param idReclutador ID del vendedor líder.
     * @return Lista de vendedores bajo su cargo.
     */
    public List<Vendedor> listarCaptadosPor(Long idReclutador) {
        return vendedorRepository.findByReclutador_IdUsuario(idReclutador);
    }

    // --- BLOQUE 3: ALTA Y ACTUALIZACIÓN CON VALIDACIÓN JERÁRQUICA ---
    /**
     * Registra un nuevo vendedor validando unicidad de credenciales, empresa asignada
     * y consistencia en la relación recursiva de captación.
     */
    @Transactional
    public Vendedor crear(VendedorRequest request) {
        if (usuarioRepository.existsByUsername(request.getUsername().trim())) {
            throw new RuntimeException("El nombre de usuario ya está en uso: " + request.getUsername());
        }
        if (vendedorRepository.existsByCodigoVendedor(request.getCodigoVendedor().trim())) {
            throw new RuntimeException("El código de vendedor ya existe: " + request.getCodigoVendedor());
        }

        Empresa empresa = empresaRepository.findById(request.getIdEmpresa())
                .orElseThrow(() -> new RuntimeException("Debe seleccionar una empresa válida para el vendedor."));

        Vendedor reclutador = resolverReclutador(null, request);

        Vendedor vendedor = new Vendedor(
                request.getUsername().trim(),
                request.getPassword(),
                request.getNombre().trim(),
                request.getDireccion().trim(),
                request.getCodigoVendedor().trim(),
                empresa,
                reclutador,
                reclutador != null ? request.getFechaCaptacion() : null
        );

        return vendedorRepository.save(vendedor);
    }

    /**
     * Actualiza los datos personales, empresa o posición en la pirámide de un vendedor.
     */
    @Transactional
    public Vendedor actualizar(Long idVendedor, VendedorRequest request) {
        Vendedor existente = buscarPorId(idVendedor);

        if (!existente.getUsername().equalsIgnoreCase(request.getUsername().trim()) &&
            usuarioRepository.existsByUsername(request.getUsername().trim())) {
            throw new RuntimeException("El nombre de usuario ya está ocupado: " + request.getUsername());
        }
        if (!existente.getCodigoVendedor().equalsIgnoreCase(request.getCodigoVendedor().trim()) &&
            vendedorRepository.existsByCodigoVendedor(request.getCodigoVendedor().trim())) {
            throw new RuntimeException("El código de vendedor ya está en uso: " + request.getCodigoVendedor());
        }

        Empresa empresa = empresaRepository.findById(request.getIdEmpresa())
                .orElseThrow(() -> new RuntimeException("La empresa seleccionada no existe."));

        Vendedor reclutador = resolverReclutador(idVendedor, request);

        existente.setUsername(request.getUsername().trim());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            existente.setPassword(request.getPassword());
        }
        existente.setNombre(request.getNombre().trim());
        existente.setDireccion(request.getDireccion().trim());
        existente.setCodigoVendedor(request.getCodigoVendedor().trim());
        existente.setEmpresa(empresa);
        existente.setReclutador(reclutador);
        existente.setFechaCaptacion(reclutador != null ? request.getFechaCaptacion() : null);

        return vendedorRepository.save(existente);
    }

    /**
     * Valida y resuelve el reclutador superior evitando autorreferencias y ciclos en la pirámide.
     */
    private Vendedor resolverReclutador(Long idVendedorActual, VendedorRequest request) {
        if (request.getIdReclutador() == null) {
            return null; // Vendedor en el nivel superior de la pirámide (sin reclutador)
        }
        if (idVendedorActual != null && idVendedorActual.equals(request.getIdReclutador())) {
            throw new RuntimeException("Un vendedor no puede ser su propio reclutador.");
        }
        if (request.getFechaCaptacion() == null) {
            throw new RuntimeException("Debe indicar la fecha de captación cuando asigna un reclutador.");
        }

        Vendedor reclutador = buscarPorId(request.getIdReclutador());

        // Verificar que no se forme un ciclo ascendente en la pirámide
        Vendedor ancestro = reclutador.getReclutador();
        while (ancestro != null) {
            if (idVendedorActual != null && idVendedorActual.equals(ancestro.getIdUsuario())) {
                throw new RuntimeException("Jerarquía inválida: se detectó un ciclo piramidal de captación.");
            }
            ancestro = ancestro.getReclutador();
        }

        return reclutador;
    }

    // --- BLOQUE 4: ELIMINACIÓN ---
    /**
     * Elimina un vendedor por su ID.
     */
    @Transactional
    public void eliminar(Long idVendedor) {
        Vendedor existente = buscarPorId(idVendedor);
        vendedorRepository.delete(existente);
    }
}
