package com.holding.holding_backend.model;

import jakarta.persistence.*;

/**
 * Entidad que representa a un Asesor profesional del Holding.
 * Presta servicios especializados a distintas empresas en determinadas áreas de mercado.
 */
@Entity // Marca la subclase como entidad JPA
@Table(name = "asesores") // Mapea a la tabla hija 'asesores'
@PrimaryKeyJoinColumn(name = "id_usuario") // PK compartida con la tabla 'usuarios'
public class Asesor extends Usuario {

    // --- BLOQUE 1: ATRIBUTOS PROPIOS DEL ASESOR ---
    @Column(name = "codigo_asesor", nullable = false, unique = true, length = 30) // Código profesional único
    private String codigoAsesor;

    @Column(name = "titulacion", nullable = false, length = 100) // Título académico o especialidad del asesor
    private String titulacion;

    // --- BLOQUE 2: CONSTRUCTORES ---
    /**
     * Constructor vacío requerido por JPA/Hibernate.
     */
    public Asesor() {
    }

    /**
     * Constructor para instanciar un nuevo Asesor con su titulación y código.
     *
     * @param username     Nombre de usuario único.
     * @param password     Contraseña de acceso.
     * @param nombre       Nombre completo del asesor.
     * @param direccion    Domicilio del asesor.
     * @param codigoAsesor Código único identificador del asesor.
     * @param titulacion   Título profesional del asesor.
     */
    public Asesor(String username, String password, String nombre, String direccion,
                  String codigoAsesor, String titulacion) {
        super(username, password, nombre, direccion, "ASESOR"); // Asigna rol ASESOR en la clase padre
        this.codigoAsesor = codigoAsesor;
        this.titulacion = titulacion;
    }

    // --- BLOQUE 3: GETTERS Y SETTERS ---
    public String getCodigoAsesor() {
        return codigoAsesor;
    }

    public void setCodigoAsesor(String codigoAsesor) {
        this.codigoAsesor = codigoAsesor;
    }

    public String getTitulacion() {
        return titulacion;
    }

    public void setTitulacion(String titulacion) {
        this.titulacion = titulacion;
    }
}
