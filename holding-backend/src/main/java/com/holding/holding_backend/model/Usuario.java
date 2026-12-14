package com.holding.holding_backend.model;

import jakarta.persistence.*;

/**
 * Clase base abstracta que representa a cualquier usuario autenticable del sistema.
 * Implementa herencia JOINED en Hibernate para especializarse en Administrador, Vendedor o Asesor.
 */
@Entity // Declara la clase como entidad persistente en JPA
@Table(name = "usuarios") // Vincula la clase padre con la tabla 'usuarios'
@Inheritance(strategy = InheritanceType.JOINED) // Cada subclase tiene su propia tabla unida por 'id_usuario'
public abstract class Usuario {

    // --- BLOQUE 1: IDENTIFICADOR PRIMARIO COMPARTIDO POR TODA LA JERARQUÍA ---
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    // --- BLOQUE 2: CREDENCIALES Y DATOS PERSONALES COMUNES ---
    @Column(name = "username", nullable = false, unique = true, length = 50) // Nombre de inicio de sesión único
    private String username;

    @Column(name = "password", nullable = false, length = 100) // Contraseña de acceso al sistema
    private String password;

    @Column(name = "nombre", nullable = false, length = 100) // Nombre completo del usuario
    private String nombre;

    @Column(name = "direccion", nullable = false, length = 150) // Domicilio registrado
    private String direccion;

    @Column(name = "rol", nullable = false, length = 20) // Discriminador lógico de rol: ADMIN, VENDEDOR o ASESOR
    private String rol;

    // --- BLOQUE 3: CONSTRUCTORES ---
    /**
     * Constructor vacío requerido por JPA/Hibernate.
     */
    public Usuario() {
    }

    /**
     * Constructor base invocado desde las subclases mediante super(...).
     *
     * @param username  Nombre de usuario único.
     * @param password  Contraseña del usuario.
     * @param nombre    Nombre completo.
     * @param direccion Dirección física.
     * @param rol       Rol asignado dentro del sistema.
     */
    public Usuario(String username, String password, String nombre, String direccion, String rol) {
        this.username = username;
        this.password = password;
        this.nombre = nombre;
        this.direccion = direccion;
        this.rol = rol;
    }

    // --- BLOQUE 4: GETTERS Y SETTERS ---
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

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
