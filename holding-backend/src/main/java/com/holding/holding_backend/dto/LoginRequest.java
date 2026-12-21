package com.holding.holding_backend.dto;

// Define el payload de entrada con las credenciales para iniciar sesión en la API.
public class LoginRequest {

    // Guarda el nombre de usuario y la contraseña enviados en la solicitud de acceso.
    private String username;
    private String password;

    // Provee el constructor vacío necesario para que Jackson deserialice el JSON.
    public LoginRequest() {
    }

    // Permite crear la solicitud con credenciales ya cargadas desde código o pruebas.
    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Expone los getters y setters para leer o asignar las credenciales durante el mapeo.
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