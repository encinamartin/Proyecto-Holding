package com.holding.holding_backend.model;

import jakarta.persistence.*;

/**
 * Entidad que representa al perfil Administrador del Holding.
 * Hereda los atributos base de Usuario y posee permisos globales de gestión.
 */
@Entity // Marca la subclase como entidad JPA
@Table(name = "administradores") // Mapea a la tabla hija 'administradores'
@PrimaryKeyJoinColumn(name = "id_usuario") // Usa 'id_usuario' como PK y FK hacia 'usuarios.id_usuario'
public class Administrador extends Usuario {

    // --- BLOQUE 1: CONSTRUCTORES ---
    /**
     * Constructor vacío requerido por JPA/Hibernate.
     */
    public Administrador() {
    }

    /**
     * Constructor para instanciar un nuevo Administrador asignando automáticamente su rol.
     *
     * @param username  Nombre de usuario único.
     * @param password  Contraseña de acceso.
     * @param nombre    Nombre completo del administrador.
     * @param direccion Dirección física del administrador.
     */
    public Administrador(String username, String password, String nombre, String direccion) {
        super(username, password, nombre, direccion, "ADMIN"); // Inicializa la clase padre con rol ADMIN
    }
}
