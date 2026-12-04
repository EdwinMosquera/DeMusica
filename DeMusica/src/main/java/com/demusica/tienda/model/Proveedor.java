package com.demusica.tienda.model;

import jakarta.persistence.*;

/** Entidad que representa la tabla PROVEEDORES */
@Entity
@Table(name = "PROVEEDORES")
public class Proveedor {

    @Id
    @Column(name = "NIT_PROV", length = 11)
    private String nitProv;

    @Column(name = "NOMBRE_PROV", nullable = false, length = 100)
    private String nombreProv;

    @Column(name = "TELEFONO_PROV")
    private Long telefonoProv;

    @Column(name = "CORREO_PROV", unique = true, length = 100)
    private String correoProv;

    @Column(name = "DIRECCION_PROV", length = 100)
    private String direccionProv;

    public Proveedor() {}

    public String getNitProv() { return nitProv; }
    public void setNitProv(String v) { this.nitProv = v; }
    public String getNombreProv() { return nombreProv; }
    public void setNombreProv(String v) { this.nombreProv = v; }
    public Long getTelefonoProv() { return telefonoProv; }
    public void setTelefonoProv(Long v) { this.telefonoProv = v; }
    public String getCorreoProv() { return correoProv; }
    public void setCorreoProv(String v) { this.correoProv = v; }
    public String getDireccionProv() { return direccionProv; }
    public void setDireccionProv(String v) { this.direccionProv = v; }
}
