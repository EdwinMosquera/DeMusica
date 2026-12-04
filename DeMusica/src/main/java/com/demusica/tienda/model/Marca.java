package com.demusica.tienda.model;

import jakarta.persistence.*;

/** Entidad que representa la tabla MARCA */
@Entity
@Table(name = "MARCA")
public class Marca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_MARCA_MAR")
    private Integer idMarcaMar;

    @Column(name = "NOMBRE_MAR", nullable = false, length = 80)
    private String nombreMar;

    public Marca() {}

    public Integer getIdMarcaMar() { return idMarcaMar; }
    public void setIdMarcaMar(Integer v) { this.idMarcaMar = v; }
    public String getNombreMar() { return nombreMar; }
    public void setNombreMar(String v) { this.nombreMar = v; }
}
