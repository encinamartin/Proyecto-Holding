package com.holding.holding_backend.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO de entrada para crear o actualizar una Empresa desde el cliente Swing,
 * transportando los identificadores de su sede, países de operación y áreas de mercado.
 */
public class EmpresaRequest {

    // --- BLOQUE 1: DATOS BÁSICOS DE LA EMPRESA ---
    private String nombre;
    private LocalDate fechaEntradaHolding;
    private Double facturacionAnual;
    private String ciudadSede;

    // --- BLOQUE 2: IDENTIFICADORES DE RELACIONES ---
    private Long idPaisSede;                 // ID único del país donde radica la sede
    private List<Long> idsPaisesOperacion;   // IDs de los países donde opera la empresa
    private List<Long> idsAreasMercado;      // IDs de las áreas de mercado que cubre

    // --- BLOQUE 3: CONSTRUCTORES ---
    public EmpresaRequest() {
    }

    // --- BLOQUE 4: GETTERS Y SETTERS ---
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

    public Long getIdPaisSede() {
        return idPaisSede;
    }

    public void setIdPaisSede(Long idPaisSede) {
        this.idPaisSede = idPaisSede;
    }

    public List<Long> getIdsPaisesOperacion() {
        return idsPaisesOperacion;
    }

    public void setIdsPaisesOperacion(List<Long> idsPaisesOperacion) {
        this.idsPaisesOperacion = idsPaisesOperacion;
    }

    public List<Long> getIdsAreasMercado() {
        return idsAreasMercado;
    }

    public void setIdsAreasMercado(List<Long> idsAreasMercado) {
        this.idsAreasMercado = idsAreasMercado;
    }
}
