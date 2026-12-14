package com.holding.holding_backend.dto;

/**
 * DTO de salida enviado al cliente Swing tras una autenticación exitosa.
 * Omite la contraseña por seguridad e informa el rol para habilitar las vistas correspondientes.
 */
public class LoginResponse {

    // --- BLOQUE 1: DATOS DE SESIÓN DEL USUARIO AUTENTICADO ---
    private Long idUsuario;   // ID único del usuario en la base de datos
    private String username;  // Nombre de inicio de sesión
    private String nombre;    // Nombre completo para mostrar en la barra de bienvenida
    private String direccion; // Domicilio registrado
    private String rol;       // Rol del sistema: ADMIN, VENDEDOR o ASESOR

    // --- BLOQUE 2: CONSTRUCTORES ---
    public LoginResponse() {
    }

    public LoginResponse(Long idUsuario, String username, String nombre, String direccion, String rol) {
        this.idUsuario = idUsuario;
        this.username = username;
        this.nombre = nombre;
        this.direccion = direccion;
        this.rol = rol;
    }

    // --- BLOQUE 3: GETTERS Y SETTERS ---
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