package com.holding.holding_backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

// Mapea cada empresa del holding a la tabla empresas con su sede, países y áreas.
@Entity
@Table(name = "empresas")
public class Empresa {

    // Define la clave primaria autoincremental de la empresa.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_empresa")
    private Long idEmpresa;

    // Guarda el nombre único, fecha de ingreso, facturación anual y ciudad sede.
    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(name = "fecha_entrada_holding", nullable = false)
    private LocalDate fechaEntradaHolding;

    @Column(name = "facturacion_anual", nullable = false)
    private Double facturacionAnual;

    @Column(name = "ciudad_sede", nullable = false, length = 100)
    private String ciudadSede;

    // Vincula la empresa con su único país sede mediante clave foránea obligatoria.
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_pais_sede", nullable = false)
    private Pais paisSede;

    // Mapea los países donde opera la empresa mediante la tabla intermedia empresa_pais_operacion.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "empresa_pais_operacion",
        joinColumns = @JoinColumn(name = "id_empresa"),
        inverseJoinColumns = @JoinColumn(name = "id_pais")
    )
    private Set<Pais> paisesOperacion = new HashSet<>();

    // Mapea las áreas de mercado cubiertas por la empresa mediante la tabla intermedia empresa_area.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "empresa_area",
        joinColumns = @JoinColumn(name = "id_empresa"),
        inverseJoinColumns = @JoinColumn(name = "id_area")
    )
    private Set<AreaMercado> areasMercado = new HashSet<>();

    // Provee el constructor por defecto requerido por JPA/Hibernate.
    public Empresa() {
    }

    // Inicializa una empresa con sus datos principales y su país sede.
    public Empresa(String nombre, LocalDate fechaEntradaHolding, Double facturacionAnual,
                   String ciudadSede, Pais paisSede) {
        this.nombre = nombre;
        this.fechaEntradaHolding = fechaEntradaHolding;
        this.facturacionAnual = facturacionAnual;
        this.ciudadSede = ciudadSede;
        this.paisSede = paisSede;
    }

    // Expone los getters y setters para leer o actualizar los atributos y relaciones.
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