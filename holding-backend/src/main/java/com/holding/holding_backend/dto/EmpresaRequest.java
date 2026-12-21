package com.holding.holding_backend.dto;

import java.time.LocalDate;
import java.util.List;

// Define el payload de entrada para crear o actualizar una empresa y sus relaciones desde la API.
public class EmpresaRequest {

    // Agrupa los datos generales, financieros y de ubicación de la empresa.
    private String nombre;
    private LocalDate fechaEntradaHolding;
    private Double facturacionAnual;
    private String ciudadSede;

    // Agrupa los identificadores de país sede, países de operación y áreas de mercado asociadas.
    private Long idPaisSede;
    private List<Long> idsPaisesOperacion;
    private List<Long> idsAreasMercado;

    // Provee el constructor por defecto requerido para deserializar el JSON entrante.
    public EmpresaRequest() {
    }

    // Expone los getters y setters para leer o asignar cada campo durante el mapeo.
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