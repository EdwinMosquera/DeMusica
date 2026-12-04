package com.demusica.tienda.model;

import jakarta.persistence.*;

/** Entidad que representa la tabla ESTADOS_COMPRA */
@Entity
@Table(name = "ESTADOS_COMPRA")
public class EstadoCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ESTADO_ECOM")
    private Integer idEstadoEcom;

    @Column(name = "NOMBRE_ECOM", nullable = false, length = 50)
    private String nombreEcom;

    public EstadoCompra() {}

    public Integer getIdEstadoEcom() {
        return idEstadoEcom;
    }

    public void setIdEstadoEcom(Integer idEstadoEcom) {
        this.idEstadoEcom = idEstadoEcom;
    }

    public String getNombreEcom() {
        return nombreEcom;
    }

    public void setNombreEcom(String nombreEcom) {
        this.nombreEcom = nombreEcom;
    }
}
