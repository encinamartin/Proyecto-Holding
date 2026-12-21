package com.holding.holding_backend.model;

import jakarta.persistence.*;

// Mapea los sectores económicos del holding a la tabla areas_mercado.
@Entity
@Table(name = "areas_mercado")
public class AreaMercado {

    // Define la clave primaria autoincremental del área de mercado.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_area")
    private Long idArea;

    // Guarda el nombre único y la descripción obligatoria del sector.
    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(name = "descripcion", nullable = false, length = 255)
    private String descripcion;

    // Provee el constructor por defecto requerido por JPA/Hibernate.
    public AreaMercado() {
    }

    // Inicializa un área de mercado con su nombre y descripción.
    public AreaMercado(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    // Expone los getters y setters para acceder o modificar los atributos de la entidad.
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