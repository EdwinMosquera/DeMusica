package com.demusica.tienda.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Entidad que representa la tabla DETALLE_PEDIDO */
@Entity
@Table(name = "DETALLE_PEDIDO")
public class DetallePedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_DETALLE_DETP")
    private Integer idDetalleDet;

    @Column(name = "CANTIDAD_DETP", nullable = false)
    private Integer cantidadDet;

    @Column(name = "PRECIO_UNITARIO_DETP", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitarioDet;

    /** Descuento EN PESOS sobre el total de la linea (no es porcentaje). */
    @Column(name = "DESCUENTO_DETP", nullable = false, precision = 12, scale = 2)
    private BigDecimal descuentoDet = BigDecimal.ZERO;

    @ManyToOne
    @JoinColumn(name = "PEDIDOS_ID_PEDIDO_DETP", nullable = false)
    private Pedido pedido;

    @ManyToOne
    @JoinColumn(name = "PRODUCTOS_ID_PRODUCTO_DETP", nullable = false)
    private Producto producto;

    @ManyToOne
    @JoinColumn(name = "FACTURAS_NUMERO_FACTURA_DETP", nullable = false)
    private Factura factura;

    public DetallePedido() {}

    public Integer getIdDetalleDet() { return idDetalleDet; }
    public void setIdDetalleDet(Integer v) { this.idDetalleDet = v; }
    public Integer getCantidadDet() { return cantidadDet; }
    public void setCantidadDet(Integer v) { this.cantidadDet = v; }
    public BigDecimal getPrecioUnitarioDet() { return precioUnitarioDet; }
    public void setPrecioUnitarioDet(BigDecimal v) { this.precioUnitarioDet = v; }
    public BigDecimal getDescuentoDet() { return descuentoDet; }
    public void setDescuentoDet(BigDecimal v) { this.descuentoDet = v; }
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido v) { this.pedido = v; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto v) { this.producto = v; }
    public Factura getFactura() { return factura; }
    public void setFactura(Factura v) { this.factura = v; }
    /** Valor de la linea: cantidad * precio - descuento (el descuento va en pesos). */
    public BigDecimal getSubtotal() {
        BigDecimal subtotal = precioUnitarioDet.multiply(BigDecimal.valueOf(cantidadDet));
        BigDecimal descuento = descuentoDet == null ? BigDecimal.ZERO : descuentoDet;
        return subtotal.subtract(descuento);
    }
}
