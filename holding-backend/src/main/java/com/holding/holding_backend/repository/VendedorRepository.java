package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.Vendedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para gestionar {@link Vendedor}, su pertenencia a una empresa
 * y su jerarquía piramidal de captaciones.
 */

public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

    // --- BLOQUE 1: BÚSQUEDAS POR CÓDIGO DE VENDEDOR ---

    /**
     * Busca un vendedor por su código comercial único.
     *
     * @param codigoVendedor Código del vendedor.
     * @return Un Optional con el vendedor encontrado.
     */
    Optional<Vendedor> findByCodigoVendedor(String codigoVendedor);

    /**
     * Verifica si ya existe un vendedor con el código comercial indicado.
     *
     * @param codigoVendedor Código a comprobar.
     * @return true si el código ya está registrado.
     */
    boolean existsByCodigoVendedor(String codigoVendedor);

    // --- BLOQUE 2: CONSULTAS DE EMPRESA Y PIRÁMIDE DE CAPTACIÓN ---

    /**
     * Obtiene todos los vendedores que trabajan para una empresa específica.
     *
     * @param idEmpresa ID de la empresa.
     * @return Lista de vendedores pertenecientes a esa empresa.
     */
    List<Vendedor> findByEmpresa_IdEmpresa(Long idEmpresa);

    /**
     * Obtiene la lista directa de vendedores captados (reclutados) por un vendedor superior.
     * Permite construir y visualizar la pirámide comercial.
     *
     * @param idReclutador ID de usuario del vendedor reclutador.
     * @return Lista de vendedores subordinados directos.
     */
    List<Vendedor> findByReclutador_IdUsuario(Long idReclutador);
}