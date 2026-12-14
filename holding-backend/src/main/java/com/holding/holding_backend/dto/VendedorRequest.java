package com.holding.holding_backend.dto;

import java.time.LocalDate;

/**
 * DTO de entrada para registrar o actualizar un Vendedor,
 * vinculándolo a su única empresa y opcionalmente a un vendedor reclutador.
 */
public class VendedorRequest {

    // --- BLOQUE 1: DATOS HEREDADOS DE USUARIO ---
    private String username;
    private String password;
    private String nombre;
    private String direccion;

    // --- BLOQUE 2: DATOS ESPECÍFICOS DE VENDEDOR Y PIRÁMIDE ---
    private String codigoVendedor;
    private Long idEmpresa;            // Obligatorio: empresa única a la que pertenece
    private Long idReclutador;         // Opcional (null si está en la cima de la pirámide)
    private LocalDate fechaCaptacion;  // Fecha en que fue captado (si tiene reclutador)

    // --- BLOQUE 3: CONSTRUCTORES ---
    public VendedorRequest() {
    }

    // --- BLOQUE 4: GETTERS Y SETTERS ---
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCodigoVendedor() {
        return codigoVendedor;
    }

    public void setCodigoVendedor(String codigoVendedor) {
        this.codigoVendedor = codigoVendedor;
    }

    public Long getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Long idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public Long getIdReclutador() {
        return idReclutador;
    }

    public void setIdReclutador(Long idReclutador) {
        this.idReclutador = idReclutador;
    }

    public LocalDate getFechaCaptacion() {
        return fechaCaptacion;
    }

    public void setFechaCaptacion(LocalDate fechaCaptacion) {
        this.fechaCaptacion = fechaCaptacion;
    }
}
