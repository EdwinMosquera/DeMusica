package com.demusica.tienda.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Entidad que representa la tabla INVENTARIOS */
@Entity
@Table(name = "INVENTARIOS")
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_INVENTARIO_INV")
    private Integer idInventariosInv;

    @Column(name = "STOCK_INV", nullable = false)
    private Integer stockInv = 0;

    @Column(name = "FECHA_ACTUALIZACION_INV")
    private LocalDate fechaActualizacionInv;

    @Column(name = "ACTIVO_INV", nullable = false, length = 1)
    private String activoInv = "S";

    @Column(name = "PRECIO_COSTO_INV", precision = 10, scale = 2)
    private BigDecimal precioCostoInv;

    @ManyToOne
    @JoinColumn(name = "PRODUCTOS_ID_PRODUCTO_INV", nullable = false)
    private Producto producto;

    public Inventario() {}

    public Integer getIdInventariosInv() { return idInventariosInv; }
    public void setIdInventariosInv(Integer v) { this.idInventariosInv = v; }
    public Integer getStockInv() { return stockInv; }
    public void setStockInv(Integer v) { this.stockInv = v; }
    public LocalDate getFechaActualizacionInv() { return fechaActualizacionInv; }
    public void setFechaActualizacionInv(LocalDate v) { this.fechaActualizacionInv = v; }
    public String getActivoInv() { return activoInv; }
    public void setActivoInv(String v) { this.activoInv = v; }
    public BigDecimal getPrecioCostoInv() { return precioCostoInv; }
    public void setPrecioCostoInv(BigDecimal v) { this.precioCostoInv = v; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto v) { this.producto = v; }

}
