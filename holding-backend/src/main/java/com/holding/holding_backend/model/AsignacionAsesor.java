package com.holding.holding_backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;

// Mapea la relación ternaria entre asesor, empresa y área de mercado sin duplicados.
@Entity
@Table(
    name = "asignacion_asesor",
    uniqueConstraints = @UniqueConstraint(columnNames = {"id_asesor", "id_empresa", "id_area"})
)
public class AsignacionAsesor {

    // Define la clave primaria autoincremental de la asignación.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asignacion")
    private Long idAsignacion;

    // Referencia al asesor, la empresa y el área de mercado involucrados en la asignación.
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_asesor", nullable = false)
    private Asesor asesor;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_empresa", nullable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_area", nullable = false)
    private AreaMercado areaMercado;

    // Guarda la fecha en que comenzó la asesoría para esa combinación.
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    // Provee el constructor por defecto requerido por JPA/Hibernate.
    public AsignacionAsesor() {
    }

    // Inicializa una asignación completa con sus entidades relacionadas y fecha de inicio.
    public AsignacionAsesor(Asesor asesor, Empresa empresa, AreaMercado areaMercado, LocalDate fechaInicio) {
        this.asesor = asesor;
        this.empresa = empresa;
        this.areaMercado = areaMercado;
        this.fechaInicio = fechaInicio;
    }

    // Expone los getters y setters para acceder o modificar los campos de la asignación.
    public Long getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(Long idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public Asesor getAsesor() {
        return asesor;
    }

    public void setAsesor(Asesor asesor) {
        this.asesor = asesor;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    public AreaMercado getAreaMercado() {
        return areaMercado;
    }

    public void setAreaMercado(AreaMercado areaMercado) {
        this.areaMercado = areaMercado;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }
}