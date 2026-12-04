package com.demusica.tienda.model;

import jakarta.persistence.*;

/** Entidad que representa la tabla ESTADOS_PRODUCTO */
@Entity
@Table(name = "ESTADOS_PRODUCTO")
public class EstadoProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ESTADO_EPR")
    private Integer idEstadoEpr;

    @Column(name = "NOMBRE_EPR", nullable = false, length = 50)
    private String nombreEpr;

    public EstadoProducto() {}

    public Integer getIdEstadoEpr() { return idEstadoEpr; }
    public void setIdEstadoEpr(Integer v) { this.idEstadoEpr = v; }
    public String getNombreEpr() { return nombreEpr; }
    public void setNombreEpr(String v) { this.nombreEpr = v; }
}
