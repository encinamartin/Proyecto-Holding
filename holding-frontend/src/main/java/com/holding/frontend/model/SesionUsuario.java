package com.holding.frontend.model;

/**
 * Modelo ligero que representa la sesión activa del usuario autenticado en el cliente Swing.
 */
public class SesionUsuario {

    private Long idUsuario;
    private String username;
    private String nombre;
    private String direccion;
    private String rol;

    public Long getIdUsuario() {
        return idUsuario;
    }

    public String getUsername() {
        return username;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getRol() {
        return rol;
    }
}