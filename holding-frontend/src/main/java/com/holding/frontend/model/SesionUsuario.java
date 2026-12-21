package com.holding.frontend.model;

// Representa los datos de solo lectura de la sesión activa en el cliente Swing.
public class SesionUsuario {

    // Almacena los identificadores, datos básicos y rol del usuario autenticado.
    private Long idUsuario;
    private String username;
    private String nombre;
    private String direccion;
    private String rol;

    // Expone los accesores de lectura para consultar los atributos de la sesión.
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