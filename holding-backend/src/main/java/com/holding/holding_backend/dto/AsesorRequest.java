package com.holding.holding_backend.dto;

/**
 * DTO de entrada para registrar o actualizar un Asesor profesional en el Holding.
 */
public class AsesorRequest {

    // --- BLOQUE 1: DATOS HEREDADOS DE USUARIO ---
    private String username;
    private String password;
    private String nombre;
    private String direccion;

    // --- BLOQUE 2: DATOS ESPECÍFICOS DE ASESOR ---
    private String codigoAsesor;
    private String titulacion;

    // --- BLOQUE 3: CONSTRUCTORES ---
    public AsesorRequest() {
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

    public String getCodigoAsesor() {
        return codigoAsesor;
    }

    public void setCodigoAsesor(String codigoAsesor) {
        this.codigoAsesor = codigoAsesor;
    }

    public String getTitulacion() {
        return titulacion;
    }

    public void setTitulacion(String titulacion) {
        this.titulacion = titulacion;
    }
}
