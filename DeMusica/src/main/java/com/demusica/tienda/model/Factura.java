package com.demusica.tienda.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Entidad que representa la tabla FACTURAS */
@Entity
@Table(name = "FACTURAS")
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "NUMERO_FACTURA_FAC")
    private Integer numeroFacturaFac;

    @Column(name = "FECHA_EMISION_FAC", nullable = false)
    private LocalDate fechaEmisionFac;

    @Column(name = "SUBTOTAL_FAC", nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotalFac;

    @Column(name = "IMPUESTO_FAC", nullable = false, precision = 14, scale = 2)
    private BigDecimal impuestoFac;

    @Column(name = "TOTAL_FAC", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalFac;

    @ManyToOne
    @JoinColumn(name = "EMPLEADOS_DOCUMENTO_FAC", nullable = false)
    private Empleado empleado;

    public Factura() {}

    public Integer getNumeroFacturaFac() { return numeroFacturaFac; }
    public void setNumeroFacturaFac(Integer v) { this.numeroFacturaFac = v; }
    public LocalDate getFechaEmisionFac() { return fechaEmisionFac; }
    public void setFechaEmisionFac(LocalDate v) { this.fechaEmisionFac = v; }
    public BigDecimal getSubtotalFac() { return subtotalFac; }
    public void setSubtotalFac(BigDecimal v) { this.subtotalFac = v; }
    public BigDecimal getImpuestoFac() { return impuestoFac; }
    public void setImpuestoFac(BigDecimal v) { this.impuestoFac = v; }
    public BigDecimal getTotalFac() { return totalFac; }
    public void setTotalFac(BigDecimal v) { this.totalFac = v; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado v) { this.empleado = v; }
}
