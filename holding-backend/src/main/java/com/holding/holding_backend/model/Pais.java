package com.holding.holding_backend.model;

import jakarta.persistence.*;

// Mapea los países del holding a la tabla paises para sedes y zonas de operación.
@Entity
@Table(name = "paises")
public class Pais {

    // Define la clave primaria autoincremental del país.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pais")
    private Long idPais;

    // Guarda el nombre único, PIB, población y capital obligatorios del país.
    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(name = "pib", nullable = false)
    private Double pib;

    @Column(name = "numero_habitantes", nullable = false)
    private Long numeroHabitantes;

    @Column(name = "capital", nullable = false, length = 100)
    private String capital;

    // Provee el constructor por defecto requerido por JPA/Hibernate.
    public Pais() {
    }

    // Inicializa un país con sus datos demográficos, económicos y geográficos.
    public Pais(String nombre, Double pib, Long numeroHabitantes, String capital) {
        this.nombre = nombre;
        this.pib = pib;
        this.numeroHabitantes = numeroHabitantes;
        this.capital = capital;
    }

    // Expone los getters y setters para acceder o modificar los atributos del país.
    public Long getIdPais() {
        return idPais;
    }

    public void setIdPais(Long idPais) {
        this.idPais = idPais;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Double getPib() {
        return pib;
    }

    public void setPib(Double pib) {
        this.pib = pib;
    }

    public Long getNumeroHabitantes() {
        return numeroHabitantes;
    }

    public void setNumeroHabitantes(Long numeroHabitantes) {
        this.numeroHabitantes = numeroHabitantes;
    }

    public String getCapital() {
        return capital;
    }

    public void setCapital(String capital) {
        this.capital = capital;
    }
}