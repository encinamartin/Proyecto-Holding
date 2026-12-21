package com.holding.holding_backend.dto;

// Define el payload de entrada para crear o actualizar un asesor desde los endpoints REST.
public class AsesorRequest {

    // Agrupa los datos comunes de cuenta y perfil heredados de la entidad de usuario.
    private String username;
    private String password;
    private String nombre;
    private String direccion;

    // Agrupa los campos propios de identificación y formación del asesor.
    private String codigoAsesor;
    private String titulacion;

    // Provee el constructor por defecto requerido para deserializar el JSON entrante.
    public AsesorRequest() {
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