package com.holding.holding_backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entidad asociativa que resuelve la relación ternaria entre Asesor, Empresa y Área de Mercado,
 * registrando la fecha en que el asesor comenzó a asesorar dicha combinación.
 */
@Entity // Marca la clase como entidad persistente
@Table(
    name = "asignacion_asesor", // Vincula con la tabla 'asignacion_asesor'
    uniqueConstraints = @UniqueConstraint(columnNames = {"id_asesor", "id_empresa", "id_area"}) // Evita duplicados ternarios
)
public class AsignacionAsesor {

    // --- BLOQUE 1: IDENTIFICADOR PRIMARIO ---
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asignacion")
    private Long idAsignacion;

    // --- BLOQUE 2: CLAVES FORÁNEAS DE LA RELACIÓN TERNARIA ---
    @ManyToOne(fetch = FetchType.EAGER) // Asesor asignado
    @JoinColumn(name = "id_asesor", nullable = false)
    private Asesor asesor;

    @ManyToOne(fetch = FetchType.EAGER) // Empresa asesorada
    @JoinColumn(name = "id_empresa", nullable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.EAGER) // Área de mercado específica del asesoramiento
    @JoinColumn(name = "id_area", nullable = false)
    private AreaMercado areaMercado;

    // --- BLOQUE 3: ATRIBUTO PROPIO DE LA RELACIÓN ---
    @Column(name = "fecha_inicio", nullable = false) // Fecha en la que inició la asesoría
    private LocalDate fechaInicio;

    // --- BLOQUE 4: CONSTRUCTORES ---
    /**
     * Constructor vacío requerido por JPA/Hibernate.
     */
    public AsignacionAsesor() {
    }

    /**
     * Constructor para crear una nueva asignación ternaria con fecha de inicio.
     *
     * @param asesor      Asesor designado.
     * @param empresa     Empresa receptora de la asesoría.
     * @param areaMercado Área de mercado cubierta en esa asesoría.
     * @param fechaInicio Fecha de comienzo de la actividad.
     */
    public AsignacionAsesor(Asesor asesor, Empresa empresa, AreaMercado areaMercado, LocalDate fechaInicio) {
        this.asesor = asesor;
        this.empresa = empresa;
        this.areaMercado = areaMercado;
        this.fechaInicio = fechaInicio;
    }

    // --- BLOQUE 5: GETTERS Y SETTERS ---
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
