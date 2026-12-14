package com.holding.holding_backend.model;

import jakarta.persistence.*;

/**
 * Entidad que representa un área de mercado o sector económico
 * en el cual operan las empresas del Holding y trabajan los asesores.
 */
@Entity // Declara la clase como entidad persistente gestionada por JPA/Hibernate
@Table(name = "areas_mercado") // Vincula la clase con la tabla 'areas_mercado'
public class AreaMercado {

    // --- BLOQUE 1: IDENTIFICADOR PRIMARIO ---
    @Id // Clave primaria de la tabla
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Autoincremental en MySQL
    @Column(name = "id_area")
    private Long idArea;

    // --- BLOQUE 2: ATRIBUTOS DEL ÁREA DE MERCADO ---
    @Column(name = "nombre", nullable = false, unique = true, length = 100) // Nombre único del sector
    private String nombre;

    @Column(name = "descripcion", nullable = false, length = 255) // Detalle de las actividades del área
    private String descripcion;

    // --- BLOQUE 3: CONSTRUCTORES ---
    /**
     * Constructor por defecto requerido por JPA/Hibernate.
     */
    public AreaMercado() {
    }

    /**
     * Constructor con parámetros para instanciar un área de mercado.
     *
     * @param nombre      Nombre único del área de mercado.
     * @param descripcion Descripción detallada de las actividades del área.
     */
    public AreaMercado(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    // --- BLOQUE 4: GETTERS Y SETTERS ---
    public Long getIdArea() {
        return idArea;
    }

    public void setIdArea(Long idArea) {
        this.idArea = idArea;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}