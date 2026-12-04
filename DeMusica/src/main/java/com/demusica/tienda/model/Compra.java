package com.demusica.tienda.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Entidad que representa la tabla COMPRAS */
@Entity
@Table(name = "COMPRAS")
public class Compra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_COMPRA_COM")
    private Integer idCompraCom;

    @Column(name = "FECHA_COMPRA_COM", nullable = false)
    private LocalDate fechaCompraCom;

    @Column(name = "TOTAL_COM", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCom = BigDecimal.ZERO;

    @Column(name = "ACTIVO_COM", nullable = false, length = 1)
    private String activoCom = "S";

    @ManyToOne
    @JoinColumn(name = "EMPLEADOS_DOCUMENTO_COM", nullable = false)
    private Empleado empleado;

    @ManyToOne
    @JoinColumn(name = "PROVEEDORES_NIT_COM", nullable = false)
    private Proveedor proveedor;

    @ManyToOne
    @JoinColumn(name = "ESTADOS_COMPRA_COM", nullable = false)
    private EstadoCompra estadoCompra;

    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DetalleCompra> detalles = new ArrayList<>();

    public Compra() {}

    public Integer getIdCompraCom() { return idCompraCom; }
    public void setIdCompraCom(Integer v) { this.idCompraCom = v; }
    public LocalDate getFechaCompraCom() { return fechaCompraCom; }
    public void setFechaCompraCom(LocalDate v) { this.fechaCompraCom = v; }
    public BigDecimal getTotalCom() { return totalCom; }
    public void setTotalCom(BigDecimal v) { this.totalCom = v; }
    public String getActivoCom() { return activoCom; }
    public void setActivoCom(String v) { this.activoCom = v; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado v) { this.empleado = v; }
    public Proveedor getProveedor() { return proveedor; }
    public void setProveedor(Proveedor v) { this.proveedor = v; }
    public EstadoCompra getEstadoCompra() {
        return estadoCompra;
    }
    public void setEstadoCompra(EstadoCompra estadoCompra) {
        this.estadoCompra = estadoCompra;
    }
    public List<DetalleCompra> getDetalles() {
        return detalles;
    }
    public void setDetalles(List<DetalleCompra> detalles) {
        this.detalles = detalles;
    }
}
