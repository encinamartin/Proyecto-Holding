package com.holding.holding_backend.dto;

/**
 * DTO de entrada que transporta las credenciales enviadas por el cliente Swing
 * durante el proceso de inicio de sesión.
 */
public class LoginRequest {

    // --- BLOQUE 1: CREDENCIALES DE ACCESO ---
    private String username; // Nombre de usuario ingresado en el formulario
    private String password; // Contraseña ingresada en el formulario

    // --- BLOQUE 2: CONSTRUCTORES ---
    /**
     * Constructor vacío requerido por Jackson para deserializar el JSON entrante.
     */
    public LoginRequest() {
    }

    /**
     * Constructor con parámetros.
     *
     * @param username Nombre de usuario.
     * @param password Contraseña.
     */
    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // --- BLOQUE 3: GETTERS Y SETTERS ---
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
}
