package com.holding.holding_backend.dto;

import java.time.LocalDate;

// Define el payload de entrada para crear una asignación ternaria entre asesor, empresa y área.
public class AsignacionRequest {

    // Guarda los identificadores de las tres entidades que participan en la asignación.
    private Long idAsesor;
    private Long idEmpresa;
    private Long idArea;

    // Registra la fecha desde la cual entra en vigencia la asignación.
    private LocalDate fechaInicio;

    // Provee el constructor por defecto necesario para deserializar el JSON entrante.
    public AsignacionRequest() {
    }

    // Expone los getters y setters para leer o asignar los datos durante el mapeo.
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