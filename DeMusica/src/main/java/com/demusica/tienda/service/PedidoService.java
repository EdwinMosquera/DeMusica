package com.demusica.tienda.service;

import com.demusica.tienda.model.*;
import com.demusica.tienda.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;
    @Autowired
    private EstadoPedidoRepository estadoPedidoRepository;
    @Autowired
    private DetallePedidoRepository detallePedidoRepository;
    @Autowired
    private FacturaRepository facturaRepository;
    @Autowired
    private ProductoRepository productoRepository;
    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private EmpleadoRepository empleadoRepository;
    @Autowired
    private InventarioRepository inventarioRepository;
    @Autowired
    private InventarioService inventarioService;

    // IVA Colombia
    private static final BigDecimal IVA_RATE = new BigDecimal("0.19");

    /* ============ CRUD basico ============ */
    public List<Pedido> listarTodos() { return pedidoRepository.findAll(); }
    public Optional<Pedido> buscarPorId(Integer id) { return pedidoRepository.findById(id); }
    public Pedido guardar(Pedido entidad) { return pedidoRepository.save(entidad); }
    public void eliminar(Integer id) { pedidoRepository.deleteById(id); }
    public boolean existe(Integer id) { return pedidoRepository.existsById(id); }

    /** True si el estado se llama CANCELADO (sin importar mayusculas). */
    private static boolean esCancelado(EstadoPedido estado) {
        return estado != null && estado.getNombreEpd() != null
                && estado.getNombreEpd().trim().equalsIgnoreCase("CANCELADO");
    }

    /**
     * Cambia el estado del pedido. Si pasa a CANCELADO devuelve al inventario
     * las unidades de cada producto del pedido, todo en la misma transaccion:
     * si algo falla no queda el pedido cancelado sin devolver el stock.
     *
     * Un pedido ya cancelado no puede cambiar de estado, para no devolver
     * el stock dos veces.
     */
    @Transactional
    public Pedido cambiarEstado(Integer idPedido, Integer idEstado) {
        Pedido p = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado"));
        EstadoPedido e = estadoPedidoRepository.findById(idEstado)
                .orElseThrow(() -> new IllegalArgumentException("Estado no valido"));

        boolean eraCancelado   = esCancelado(p.getEstadoPedido());
        boolean seraCancelado  = esCancelado(e);

        if (eraCancelado && !seraCancelado) {
            throw new IllegalStateException(
                    "El pedido ya fue cancelado y su stock ya se devolvio al inventario; "
                            + "no se puede cambiar el estado");
        }

        p.setEstadoPedido(e);
        Pedido guardado = pedidoRepository.save(p);

        // Cancelacion: devolver al inventario lo que se habia descontado
        if (!eraCancelado && seraCancelado) {
            for (DetallePedido d : detallePedidoRepository.findByPedido_IdPedidoPed(idPedido)) {
                inventarioService.sumarStock(
                        d.getProducto().getIdProductoPro(), d.getCantidadDet());
            }
        }
        return guardado;
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarDeCliente(String documentoCli) {
        return pedidoRepository.findByCliente_DocumentoCliOrderByFechaPedDesc(documentoCli);
    }

    /* ============ CHECKOUT por carrito ============ */

    /** Linea del carrito enviada desde el navegador. */
    public record LineaPedidoInput(Integer idProducto, Integer cantidad) {}

    /** Holder interno para no buscar productos/inventarios dos veces. */
    private record LineaResuelta(Producto producto, Inventario inventario,
                                 Integer cantidad, BigDecimal precio) {}

    /**
     * Crea UN Pedido + UNA Factura para todo el carrito, con un DetallePedido
     * por cada linea, en una sola transaccion. Valida stock antes de crear nada
     * y descuenta inventario al final.
     *
     * Reemplaza al antiguo procedimiento Oracle PKG_VENTAS.SP_CREAR_PEDIDO_COMPLETO.
     * Implementacion en Java puro: portable a cualquier base de datos (MySQL,
     * PostgreSQL, etc.) y sin el bug de pedidos duplicados que ocurria al llamar
     * el procedimiento dentro de un bucle.
     *
     * El estado inicial es PENDIENTE (o id=1 como respaldo).
     * El empleado es SISTEMA (sembrado en AuthController).
     */
    @Transactional
    public Pedido crearPedidoCliente(String documentoCliente, List<LineaPedidoInput> lineas) {

        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException("El carrito esta vacio");
        }

        final String DOC_SISTEMA = "SYSTEM";

        Cliente cliente = clienteRepository.findById(documentoCliente)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cliente no encontrado: " + documentoCliente));

        Empleado sistema = empleadoRepository.findById(DOC_SISTEMA)
                .orElseThrow(() -> new IllegalStateException(
                        "El empleado SISTEMA no existe. Reinicia la aplicacion para sembrarlo."));

        EstadoPedido pendiente = estadoPedidoRepository.findFirstByNombreEpdIgnoreCase("PENDIENTE")
                .or(() -> estadoPedidoRepository.findById(1))
                .orElseThrow(() -> new IllegalStateException(
                        "No existe el estado de pedido PENDIENTE (id 1). Revisa los datos semilla."));

        // 1) Validar cada linea y acumular el total.
        //    El precio de venta del producto YA incluye IVA (convencion DeMusica).
        List<LineaResuelta> resueltas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (LineaPedidoInput linea : lineas) {
            if (linea.cantidad() == null || linea.cantidad() <= 0) {
                throw new IllegalArgumentException(
                        "Cantidad invalida para el producto " + linea.idProducto());
            }

            Producto prod = productoRepository.findById(linea.idProducto())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Producto no encontrado: " + linea.idProducto()));

            // Solo cuenta el inventario ACTIVO, igual que FN_STOCK_DISPONIBLE y los
            // triggers de la base. Si no hay registro activo, el disponible es 0.
            Optional<Inventario> activo =
                    inventarioRepository.findActivoByProducto(linea.idProducto());

            int disponible = activo
                    .map(i -> i.getStockInv() == null ? 0 : i.getStockInv())
                    .orElse(0);

            // Estado del producto (Agotado / Descontinuado) y stock en cero:
            // misma regla que usa la tienda para desactivar el boton.
            String motivo = ProductoService.motivoNoDisponible(prod, disponible);
            if (motivo != null) {
                throw new IllegalStateException(prod.getNombrePro() + ": " + motivo);
            }

            Inventario inv = activo.orElseThrow();   // disponible > 0: siempre existe

            if (disponible < linea.cantidad()) {
                throw new IllegalStateException(
                        "Stock insuficiente para " + prod.getNombrePro()
                                + ". Disponible: " + disponible
                                + ", solicitado: " + linea.cantidad());
            }

            BigDecimal precio = prod.getPrecioVentaPro();
            total = total.add(precio.multiply(BigDecimal.valueOf(linea.cantidad())));
            resueltas.add(new LineaResuelta(prod, inv, linea.cantidad(), precio));
        }

        // 2) IVA "ya incluido" al 19%: subtotal = total / 1.19 ; impuesto = total - subtotal
        BigDecimal divisor  = BigDecimal.ONE.add(IVA_RATE);
        BigDecimal subtotal = total.divide(divisor, 2, RoundingMode.HALF_UP);
        BigDecimal impuesto = total.subtract(subtotal);

        // 3) UNA factura para todo el carrito
        Factura factura = new Factura();
        factura.setFechaEmisionFac(LocalDate.now());
        factura.setSubtotalFac(subtotal);
        factura.setImpuestoFac(impuesto);
        factura.setTotalFac(total);
        factura.setEmpleado(sistema);
        factura = facturaRepository.save(factura);

        // 4) UN pedido para todo el carrito
        Pedido pedido = new Pedido();
        pedido.setFechaPed(LocalDate.now());
        pedido.setEmpleado(sistema);
        pedido.setCliente(cliente);
        pedido.setEstadoPedido(pendiente);
        pedido = pedidoRepository.save(pedido);

        // 5) Detalles + descuento de inventario
        for (LineaResuelta r : resueltas) {
            DetallePedido det = new DetallePedido();
            det.setPedido(pedido);
            det.setProducto(r.producto());
            det.setFactura(factura);
            det.setCantidadDet(r.cantidad());
            det.setPrecioUnitarioDet(r.precio());
            det.setDescuentoDet(BigDecimal.ZERO);
            detallePedidoRepository.save(det);

            Inventario inv = r.inventario();
            inv.setStockInv(inv.getStockInv() - r.cantidad());
            inv.setFechaActualizacionInv(LocalDate.now());
            inventarioRepository.save(inv);
        }

        return pedido;
    }
}
