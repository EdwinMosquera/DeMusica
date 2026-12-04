package com.demusica.tienda.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Entidad que representa la tabla PEDIDOS */
@Entity
@Table(name = "PEDIDOS")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PEDIDO_PED")
    private Integer idPedidoPed;

    @Column(name = "FECHA_PED", nullable = false)
    private LocalDate fechaPed;

    @ManyToOne
    @JoinColumn(name = "EMPLEADOS_DOCUMENTO_PED", nullable = false)
    private Empleado empleado;

    @ManyToOne
    @JoinColumn(name = "CLIENTES_DOCUMENTO_PED", nullable = false)
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "ESTADOS_ID_ESTADO_PED", nullable = false)
    private EstadoPedido estadoPedido;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DetallePedido> detalles = new ArrayList<>();

    public Pedido() {}

    public List<DetallePedido> getDetalles() {
        return detalles;
    }
    public void setDetalles(List<DetallePedido> detalles) {
        this.detalles = detalles;
    }
    public Integer getIdPedidoPed() { return idPedidoPed; }
    public void setIdPedidoPed(Integer v) { this.idPedidoPed = v; }
    public LocalDate getFechaPed() { return fechaPed; }
    public void setFechaPed(LocalDate v) { this.fechaPed = v; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado v) { this.empleado = v; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente v) { this.cliente = v; }
    public EstadoPedido getEstadoPedido() { return estadoPedido; }
    public void setEstadoPedido(EstadoPedido v) { this.estadoPedido = v; }

}
