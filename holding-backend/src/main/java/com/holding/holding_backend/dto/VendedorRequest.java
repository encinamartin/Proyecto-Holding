package com.holding.holding_backend.dto;

import java.time.LocalDate;

// Define el payload de entrada para crear o actualizar un vendedor y su vínculo jerárquico.
public class VendedorRequest {

    // Agrupa los datos comunes de cuenta y perfil heredados de la entidad de usuario.
    private String username;
    private String password;
    private String nombre;
    private String direccion;

    // Agrupa el código, la empresa asignada, el reclutador opcional y la fecha de captación.
    private String codigoVendedor;
    private Long idEmpresa;
    private Long idReclutador;
    private LocalDate fechaCaptacion;

    // Provee el constructor por defecto requerido para deserializar el JSON entrante.
    public VendedorRequest() {
    }

    // Expone los getters y setters para leer o asignar cada campo durante el mapeo.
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