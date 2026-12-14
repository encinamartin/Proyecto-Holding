package com.holding.holding_backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidad central que representa una empresa perteneciente al Holding.
 * Gestiona su sede única, sus múltiples países de operación y las áreas de mercado que cubre.
 */
@Entity // Marca la clase como entidad JPA
@Table(name = "empresas") // Mapea la clase a la tabla 'empresas'
public class Empresa {

    // --- BLOQUE 1: IDENTIFICADOR Y DATOS BÁSICOS DE LA EMPRESA ---
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_empresa")
    private Long idEmpresa;

    @Column(name = "nombre", nullable = false, unique = true, length = 100) // Nombre comercial único
    private String nombre;

    @Column(name = "fecha_entrada_holding", nullable = false) // Fecha de incorporación al grupo
    private LocalDate fechaEntradaHolding;

    @Column(name = "facturacion_anual", nullable = false) // Volumen anual de ingresos
    private Double facturacionAnual;

    @Column(name = "ciudad_sede", nullable = false, length = 100) // Ciudad donde radica su sede
    private String ciudadSede;

    // --- BLOQUE 2: RELACIÓN MUCHOS-A-UNO CON EL PAÍS SEDE ---
    // Muchas empresas pueden tener sede en un mismo país, pero cada empresa tiene una única sede.
    @ManyToOne(fetch = FetchType.EAGER) // Carga automáticamente los datos del país sede al consultar la empresa
    @JoinColumn(name = "id_pais_sede", nullable = false) // Columna FK en la tabla 'empresas'
    private Pais paisSede;

    // --- BLOQUE 3: RELACIÓN MUCHOS-A-MUCHOS CON PAÍSES DE OPERACIÓN ---
    // Una empresa opera en varios países y un país aloja operaciones de varias empresas.
    // Hibernate gestiona automáticamente la tabla intermedia 'empresa_pais_operacion'.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "empresa_pais_operacion", // Nombre exacto de la tabla intermedia en MySQL
        joinColumns = @JoinColumn(name = "id_empresa"), // FK que apunta a esta empresa
        inverseJoinColumns = @JoinColumn(name = "id_pais") // FK que apunta a cada país donde opera
    )
    private Set<Pais> paisesOperacion = new HashSet<>();

    // --- BLOQUE 4: RELACIÓN MUCHOS-A-MUCHOS CON ÁREAS DE MERCADO ---
    // Una empresa puede cubrir varias áreas de mercado y cada área puede ser cubierta por varias empresas.
    // Hibernate gestiona automáticamente la tabla intermedia 'empresa_area'.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "empresa_area", // Nombre exacto de la tabla intermedia en MySQL
        joinColumns = @JoinColumn(name = "id_empresa"), // FK que apunta a esta empresa
        inverseJoinColumns = @JoinColumn(name = "id_area") // FK que apunta a cada área cubierta
    )
    private Set<AreaMercado> areasMercado = new HashSet<>();

    // --- BLOQUE 5: CONSTRUCTORES ---
    /**
     * Constructor por defecto requerido por JPA/Hibernate.
     */
    public Empresa() {
    }

    /**
     * Constructor con parámetros principales para crear una empresa.
     *
     * @param nombre              Nombre único de la empresa.
     * @param fechaEntradaHolding Fecha de ingreso al Holding.
     * @param facturacionAnual    Facturación anual registrada.
     * @param ciudadSede          Ciudad donde se ubica la sede.
     * @param paisSede            País donde radica su sede principal.
     */
    public Empresa(String nombre, LocalDate fechaEntradaHolding, Double facturacionAnual,
                   String ciudadSede, Pais paisSede) {
        this.nombre = nombre;
        this.fechaEntradaHolding = fechaEntradaHolding;
        this.facturacionAnual = facturacionAnual;
        this.ciudadSede = ciudadSede;
        this.paisSede = paisSede;
    }

    // --- BLOQUE 6: GETTERS Y SETTERS ---
    public Long getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Long idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFechaEntradaHolding() {
        return fechaEntradaHolding;
    }

    public void setFechaEntradaHolding(LocalDate fechaEntradaHolding) {
        this.fechaEntradaHolding = fechaEntradaHolding;
    }

    public Double getFacturacionAnual() {
        return facturacionAnual;
    }

    public void setFacturacionAnual(Double facturacionAnual) {
        this.facturacionAnual = facturacionAnual;
    }

    public String getCiudadSede() {
        return ciudadSede;
    }

    public void setCiudadSede(String ciudadSede) {
        this.ciudadSede = ciudadSede;
    }

    public Pais getPaisSede() {
        return paisSede;
    }

    public void setPaisSede(Pais paisSede) {
        this.paisSede = paisSede;
    }

    public Set<Pais> getPaisesOperacion() {
        return paisesOperacion;
    }

    public void setPaisesOperacion(Set<Pais> paisesOperacion) {
        this.paisesOperacion = paisesOperacion;
    }

    public Set<AreaMercado> getAreasMercado() {
        return areasMercado;
    }

    public void setAreasMercado(Set<AreaMercado> areasMercado) {
        this.areasMercado = areasMercado;
    }
}
