package com.holding.holding_backend.model;

import jakarta.persistence.*;

// Mapea el perfil administrador como subclase de Usuario enlazada por id_usuario.
@Entity
@Table(name = "administradores")
@PrimaryKeyJoinColumn(name = "id_usuario")
public class Administrador extends Usuario {

    // Provee el constructor por defecto requerido por JPA/Hibernate.
    public Administrador() {
    }

    // Inicializa un administrador nuevo asignando de forma fija el rol ADMIN.
    public Administrador(String username, String password, String nombre, String direccion) {
        super(username, password, nombre, direccion, "ADMIN");
    }
}