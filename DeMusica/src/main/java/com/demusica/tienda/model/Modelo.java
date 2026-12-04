package com.demusica.tienda.model;

import jakarta.persistence.*;

/** Entidad que representa la tabla MODELO */
@Entity
@Table(name = "MODELO")
public class Modelo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_MODELO_MOD")
    private Integer idModeloMod;

    @Column(name = "NOMBRE_MOD", nullable = false, length = 80)
    private String nombreMod;

    public Modelo() {}

    public Integer getIdModeloMod() { return idModeloMod; }
    public void setIdModeloMod(Integer v) { this.idModeloMod = v; }
    public String getNombreMod() { return nombreMod; }
    public void setNombreMod(String v) { this.nombreMod = v; }
}
