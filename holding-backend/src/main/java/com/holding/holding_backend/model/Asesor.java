package com.holding.holding_backend.model;

import jakarta.persistence.*;

// Mapea el perfil asesor como subclase de Usuario enlazada por id_usuario.
@Entity
@Table(name = "asesores")
@PrimaryKeyJoinColumn(name = "id_usuario")
public class Asesor extends Usuario {

    // Guarda el código único y la titulación profesional del asesor.
    @Column(name = "codigo_asesor", nullable = false, unique = true, length = 30)
    private String codigoAsesor;

    @Column(name = "titulacion", nullable = false, length = 100)
    private String titulacion;

    // Provee el constructor por defecto requerido por JPA/Hibernate.
    public Asesor() {
    }

    // Inicializa un asesor nuevo fijando el rol ASESOR y cargando sus datos profesionales.
    public Asesor(String username, String password, String nombre, String direccion,
                  String codigoAsesor, String titulacion) {
        super(username, password, nombre, direccion, "ASESOR");
        this.codigoAsesor = codigoAsesor;
        this.titulacion = titulacion;
    }

    // Expone los getters y setters para acceder o modificar los atributos del asesor.
    public String getCodigoAsesor() {
        return codigoAsesor;
    }

    public void setCodigoAsesor(String codigoAsesor) {
        this.codigoAsesor = codigoAsesor;
    }

    public String getTitulacion() {
        return titulacion;
    }

    public void setTitulacion(String titulacion) {
        this.titulacion = titulacion;
    }
}