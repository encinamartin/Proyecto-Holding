package com.holding.holding_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entidad que representa a un Vendedor del Holding.
 * Pertenece a una única empresa y participa en una jerarquía piramidal de captación.
 */
@Entity // Marca la subclase como entidad JPA
@Table(name = "vendedores") // Mapea a la tabla hija 'vendedores'
@PrimaryKeyJoinColumn(name = "id_usuario") // PK compartida con la tabla 'usuarios'
public class Vendedor extends Usuario {

    // --- BLOQUE 1: ATRIBUTO PROPIO DEL VENDEDOR ---
    @Column(name = "codigo_vendedor", nullable = false, unique = true, length = 30) // Identificador comercial único
    private String codigoVendedor;

    // --- BLOQUE 2: RELACIÓN MUCHOS-A-UNO CON EMPRESA (UN VENDEDOR = UNA ÚNICA EMPRESA) ---
    @ManyToOne(fetch = FetchType.EAGER) // Carga los datos de la empresa a la que pertenece
    @JoinColumn(name = "id_empresa", nullable = false) // Columna FK obligatoria hacia 'empresas'
    private Empresa empresa;

    // --- BLOQUE 3: RELACIÓN RECURSIVA DE CAPTACIÓN (PIRÁMIDE DE VENDEDORES) ---
    // Apunta a otro Vendedor que lo reclutó; es NULL si el vendedor está en la cima de la pirámide.
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_reclutador", nullable = true) // FK hacia 'vendedores.id_usuario'
    @JsonIgnoreProperties({"reclutador", "empresa"}) // Corta ciclos infinitos al convertir la jerarquía a JSON
    private Vendedor reclutador;

    @Column(name = "fecha_captacion", nullable = true) // Fecha en que el reclutador captó a este vendedor
    private LocalDate fechaCaptacion;

    // --- BLOQUE 4: CONSTRUCTORES ---
    /**
     * Constructor vacío requerido por JPA/Hibernate.
     */
    public Vendedor() {
    }

    /**
     * Constructor completo para registrar un nuevo Vendedor en el sistema.
     *
     * @param username       Nombre de usuario único.
     * @param password       Contraseña de acceso.
     * @param nombre         Nombre completo del vendedor.
     * @param direccion      Domicilio del vendedor.
     * @param codigoVendedor Código interno único del vendedor.
     * @param empresa        Empresa única para la que trabaja.
     * @param reclutador     Vendedor superior que lo captó (puede ser null).
     * @param fechaCaptacion Fecha de captación (puede ser null si no tiene reclutador).
     */
    public Vendedor(String username, String password, String nombre, String direccion,
                    String codigoVendedor, Empresa empresa, Vendedor reclutador, LocalDate fechaCaptacion) {
        super(username, password, nombre, direccion, "VENDEDOR"); // Asigna rol VENDEDOR en la superclase
        this.codigoVendedor = codigoVendedor;
        this.empresa = empresa;
        this.reclutador = reclutador;
        this.fechaCaptacion = fechaCaptacion;
    }

    // --- BLOQUE 5: GETTERS Y SETTERS ---
    public String getCodigoVendedor() {
        return codigoVendedor;
    }

    public void setCodigoVendedor(String codigoVendedor) {
        this.codigoVendedor = codigoVendedor;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    public Vendedor getReclutador() {
        return reclutador;
    }

    public void setReclutador(Vendedor reclutador) {
        this.reclutador = reclutador;
    }

    public LocalDate getFechaCaptacion() {
        return fechaCaptacion;
    }

    public void setFechaCaptacion(LocalDate fechaCaptacion) {
        this.fechaCaptacion = fechaCaptacion;
    }
}