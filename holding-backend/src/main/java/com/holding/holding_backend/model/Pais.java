package com.holding.holding_backend.model;

import jakarta.persistence.*;

/**
 * Entidad que representa un país dentro del dominio del Holding.
 * Puede actuar como sede principal de una empresa o como territorio de operación.
 */
@Entity // Indica a Hibernate que esta clase se mapea a una tabla de la base de datos
@Table(name = "paises") // Vincula la clase con la tabla 'paises' de MySQL
public class Pais {

    // --- BLOQUE 1: IDENTIFICADOR PRIMARIO ---
    @Id // Marca el atributo como clave primaria (PK)
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Delega el autoincremento a MySQL (AUTO_INCREMENT)
    @Column(name = "id_pais")
    private Long idPais;

    // --- BLOQUE 2: ATRIBUTOS PROPIOS DEL PAÍS ---
    @Column(name = "nombre", nullable = false, unique = true, length = 100) // Obligatorio y sin duplicados
    private String nombre;

    @Column(name = "pib", nullable = false) // Producto Interno Bruto obligatorio
    private Double pib;

    @Column(name = "numero_habitantes", nullable = false) // Cantidad total de población
    private Long numeroHabitantes;

    @Column(name = "capital", nullable = false, length = 100) // Ciudad capital del país
    private String capital;

    // --- BLOQUE 3: CONSTRUCTORES ---
    /**
     * Constructor vacío obligatorio para que Hibernate pueda instanciar objetos al leer de la BD.
     */
    public Pais() {
    }

    /**
     * Constructor con parámetros para crear un país nuevo desde el código.
     *
     * @param nombre           Nombre oficial del país.
     * @param pib              Producto Interno Bruto del país.
     * @param numeroHabitantes Cantidad total de habitantes.
     * @param capital          Ciudad capital del país.
     */
    public Pais(String nombre, Double pib, Long numeroHabitantes, String capital) {
        this.nombre = nombre;
        this.pib = pib;
        this.numeroHabitantes = numeroHabitantes;
        this.capital = capital;
    }

    // --- BLOQUE 4: GETTERS Y SETTERS (ENCAPSULAMIENTO) ---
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