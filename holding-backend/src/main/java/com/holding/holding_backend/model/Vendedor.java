package com.holding.holding_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDate;

// Mapea el perfil vendedor como subclase de Usuario con su empresa y jerarquía de captación.
@Entity
@Table(name = "vendedores")
@PrimaryKeyJoinColumn(name = "id_usuario")
public class Vendedor extends Usuario {

    // Guarda el código comercial único del vendedor.
    @Column(name = "codigo_vendedor", nullable = false, unique = true, length = 30)
    private String codigoVendedor;

    // Vincula al vendedor con la única empresa del holding a la que pertenece.
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_empresa", nullable = false)
    private Empresa empresa;

    // Referencia al vendedor reclutador opcional y corta ciclos al serializar a JSON.
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_reclutador", nullable = true)
    @JsonIgnoreProperties({"reclutador", "empresa"})
    private Vendedor reclutador;

    // Registra la fecha en que se produjo la captación cuando existe reclutador.
    @Column(name = "fecha_captacion", nullable = true)
    private LocalDate fechaCaptacion;

    // Provee el constructor por defecto requerido por JPA/Hibernate.
    public Vendedor() {
    }

    // Inicializa un vendedor nuevo fijando el rol VENDEDOR y sus datos de red.
    public Vendedor(String username, String password, String nombre, String direccion,
                    String codigoVendedor, Empresa empresa, Vendedor reclutador, LocalDate fechaCaptacion) {
        super(username, password, nombre, direccion, "VENDEDOR");
        this.codigoVendedor = codigoVendedor;
        this.empresa = empresa;
        this.reclutador = reclutador;
        this.fechaCaptacion = fechaCaptacion;
    }

    // Expone los getters y setters para acceder o modificar los atributos y relaciones.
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