package com.demusica.tienda.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Entidad que representa la tabla DETALLE_COMPRA */
@Entity
@Table(name = "DETALLE_COMPRA")
public class DetalleCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_DETALLE_DET")
    private Integer idDetalleDet;

    @Column(name = "CANTIDAD_DET", nullable = false)
    private Integer cantidadDet;

    @Column(name = "PRECIO_UNITARIO_DET", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitarioDet;

    @ManyToOne
    @JoinColumn(name = "COMPRAS_ID_COMPRA_DET", nullable = false)
    private Compra compra;

    @ManyToOne
    @JoinColumn(name = "PRODUCTOS_ID_PRODUCTO_DET", nullable = false)
    private Producto producto;

    public DetalleCompra() {}

    public Integer getIdDetalleDet() { return idDetalleDet; }
    public void setIdDetalleDet(Integer v) { this.idDetalleDet = v; }
    public Integer getCantidadDet() { return cantidadDet; }
    public void setCantidadDet(Integer v) { this.cantidadDet = v; }
    public BigDecimal getPrecioUnitarioDet() { return precioUnitarioDet; }
    public void setPrecioUnitarioDet(BigDecimal v) { this.precioUnitarioDet = v; }
    public Compra getCompra() { return compra; }
    public void setCompra(Compra v) { this.compra = v; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto v) { this.producto = v; }
    public BigDecimal getSubtotal() {
        return precioUnitarioDet.multiply(BigDecimal.valueOf(cantidadDet));
    }
}
