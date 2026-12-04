package com.demusica.tienda.model;

import jakarta.persistence.*;

/** Entidad que representa la tabla ESTADOS_PEDIDO */
@Entity
@Table(name = "ESTADOS_PEDIDO")
public class EstadoPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ESTADO_EPD")
    private Integer idEstadoEpd;

    @Column(name = "NOMBRE_EPD", nullable = false, length = 50)
    private String nombreEpd;

    public EstadoPedido() {}

    public Integer getIdEstadoEpd() { return idEstadoEpd; }
    public void setIdEstadoEpd(Integer v) { this.idEstadoEpd = v; }
    public String getNombreEpd() { return nombreEpd; }
    public void setNombreEpd(String v) { this.nombreEpd = v; }
}
