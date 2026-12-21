package com.holding.holding_backend.dto;

// Define la respuesta de sesión enviada tras un login válido sin exponer la contraseña.
public class LoginResponse {

    // Agrupa los datos de identidad, domicilio y rol del usuario autenticado.
    private Long idUsuario;
    private String username;
    private String nombre;
    private String direccion;
    private String rol;

    // Provee el constructor por defecto requerido por Jackson para serializar o instanciar.
    public LoginResponse() {
    }

    // Construye la respuesta completa de sesión desde la capa de autenticación.
    public LoginResponse(Long idUsuario, String username, String nombre, String direccion, String rol) {
        this.idUsuario = idUsuario;
        this.username = username;
        this.nombre = nombre;
        this.direccion = direccion;
        this.rol = rol;
    }

    // Expone los getters y setters para leer o asignar los datos de sesión.
    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}