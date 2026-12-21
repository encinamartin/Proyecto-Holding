package com.holding.holding_backend.model;

import jakarta.persistence.*;

// Define la entidad base abstracta de usuarios con herencia JOINED hacia tablas por rol.
@Entity
@Table(name = "usuarios")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Usuario {

    // Define la clave primaria autoincremental compartida por toda la jerarquía.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    // Guarda las credenciales, datos personales y rol lógico del usuario.
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "direccion", nullable = false, length = 150)
    private String direccion;

    @Column(name = "rol", nullable = false, length = 20)
    private String rol;

    // Provee el constructor por defecto requerido por JPA/Hibernate.
    public Usuario() {
    }

    // Inicializa los atributos comunes de usuario invocado desde cada subclase.
    public Usuario(String username, String password, String nombre, String direccion, String rol) {
        this.username = username;
        this.password = password;
        this.nombre = nombre;
        this.direccion = direccion;
        this.rol = rol;
    }

    // Expone los getters y setters para acceder o modificar los campos comunes.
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