package com.holding.holding_backend.dto;

import java.time.LocalDate;

/**
 * DTO de entrada para vincular un Asesor con una Empresa y un Área de Mercado
 * a partir de una fecha de inicio determinada.
 */
public class AsignacionRequest {

    // --- BLOQUE 1: IDENTIFICADORES DE LA RELACIÓN TERNARIA ---
    private Long idAsesor;
    private Long idEmpresa;
    private Long idArea;

    // --- BLOQUE 2: ATRIBUTO PROPIO DE LA ASIGNACIÓN ---
    private LocalDate fechaInicio;

    // --- BLOQUE 3: CONSTRUCTORES ---
    public AsignacionRequest() {
    }

    // --- BLOQUE 4: GETTERS Y SETTERS ---
    public Long getIdAsesor() {
        return idAsesor;
    }

    public void setIdAsesor(Long idAsesor) {
        this.idAsesor = idAsesor;
    }

    public Long getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Long idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public Long getIdArea() {
        return idArea;
    }

    public void setIdArea(Long idArea) {
        this.idArea = idArea;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }
}
