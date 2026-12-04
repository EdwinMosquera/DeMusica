package com.demusica.tienda.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/** Entidad que representa la tabla PRODUCTOS */
@Entity
@Table(name = "PRODUCTOS")
@AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PRODUCTO_PRO")
    private Integer idProductoPro;

    @Column(name = "NOMBRE_PRO", nullable = false, length = 80)
    private String nombrePro;

    @Column(name = "DESCRIPCION_PRO", length = 100)
    private String descripcionPro;

    @Column(name = "PRECIO_VENTA_PRO", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioVentaPro;

    @Column(name = "IMAGEN_URL_PRO", length = 100)
    private String imagenUrlPro;

    @ManyToOne
    @JoinColumn(name = "ID_CATEGORIA_PRO", nullable = false)
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "MARCA_ID_MARCA_PRO", nullable = false)
    private Marca marca;

    @ManyToOne
    @JoinColumn(name = "MODELO_ID_MODELO_PRO", nullable = false)
    private Modelo modelo;

    @ManyToOne
    @JoinColumn(name = "ESTADOS_PRODUCTO_ID_ESTADO_PRO", nullable = false)
    private EstadoProducto estadoProducto;

    public Producto() {}

    public Integer getIdProductoPro() { return idProductoPro; }
    public void setIdProductoPro(Integer v) { this.idProductoPro = v; }
    public String getNombrePro() { return nombrePro; }
    public void setNombrePro(String v) { this.nombrePro = v; }
    public String getDescripcionPro() { return descripcionPro; }
    public void setDescripcionPro(String v) { this.descripcionPro = v; }
    public BigDecimal getPrecioVentaPro() { return precioVentaPro; }
    public void setPrecioVentaPro(BigDecimal v) { this.precioVentaPro = v; }
    public String getImagenUrlPro() { return imagenUrlPro; }
    public void setImagenUrlPro(String v) { this.imagenUrlPro = v; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria v) { this.categoria = v; }
    public Marca getMarca() { return marca; }
    public void setMarca(Marca v) { this.marca = v; }
    public Modelo getModelo() { return modelo; }
    public void setModelo(Modelo v) { this.modelo = v; }
    public EstadoProducto getEstadoProducto() { return estadoProducto; }
    public void setEstadoProducto(EstadoProducto v) { this.estadoProducto = v; }
}
