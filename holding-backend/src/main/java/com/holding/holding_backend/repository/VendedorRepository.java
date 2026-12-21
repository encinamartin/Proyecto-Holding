package com.holding.holding_backend.repository;

import com.holding.holding_backend.model.Vendedor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// Expone operaciones CRUD, validación por código y consultas de red para Vendedor.
public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

    // Busca un vendedor por su código comercial único y comprueba si ya está registrado.
    Optional<Vendedor> findByCodigoVendedor(String codigoVendedor);

    boolean existsByCodigoVendedor(String codigoVendedor);

    // Lista los vendedores de una empresa y los captados directamente por un reclutador.
    List<Vendedor> findByEmpresa_IdEmpresa(Long idEmpresa);

    List<Vendedor> findByReclutador_IdUsuario(Long idReclutador);
}