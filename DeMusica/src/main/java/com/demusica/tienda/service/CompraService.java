package com.demusica.tienda.service;

import com.demusica.tienda.model.*;
import com.demusica.tienda.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Compra — lógica de negocio */
@Service
public class CompraService {

    @Autowired
    private CompraRepository compraRepository;
    @Autowired
    private EmpleadoRepository empleadoRepository;
    @Autowired
    private ProveedorRepository proveedorRepository;
    @Autowired
    private EstadoCompraRepository estadoCompraRepository;
    @Autowired
    private ProductoRepository productoRepository;
    @Autowired
    private InventarioService inventarioService;

    /** Listar todos los registros */
    public List<Compra> listarTodos() {
        return compraRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Compra> buscarPorId(Integer id) {
        return compraRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public Compra guardar(Compra entidad) {
        return compraRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        compraRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return compraRepository.existsById(id);
    }

    /** Estructura simple para recibir lineas desde el controlador. */
    public static class LineaCompraInput {
        public Integer idProducto;
        public Integer cantidad;
        public BigDecimal precioUnitario;

        public LineaCompraInput() {}
        public LineaCompraInput(Integer idProducto, Integer cantidad, BigDecimal precioUnitario) {
            this.idProducto = idProducto;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
        }
    }

    /**
     * Crea una compra y sus detalles. Si la compra se marca como RECIBIDA
     * actualiza el stock automaticamente.
     */
    @Transactional
    public Compra crearCompra(String docEmpleado, String nitProveedor,
                              Integer idEstado, List<LineaCompraInput> lineas) {

        Empleado emp = empleadoRepository.findById(docEmpleado)
                .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado"));
        Proveedor prov = proveedorRepository.findById(nitProveedor)
                .orElseThrow(() -> new IllegalArgumentException("Proveedor no encontrado"));
        EstadoCompra est = estadoCompraRepository.findById(idEstado)
                .orElseThrow(() -> new IllegalArgumentException("Estado de compra no valido"));

        Compra c = new Compra();
        c.setFechaCompraCom(LocalDate.now());
        c.setEmpleado(emp);
        c.setProveedor(prov);
        c.setEstadoCompra(est);
        c.setActivoCom("1");

        BigDecimal total = BigDecimal.ZERO;
        for (LineaCompraInput linea : lineas) {
            Producto p = productoRepository.findById(linea.idProducto)
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
            DetalleCompra det = new DetalleCompra();
            det.setCompra(c);
            det.setProducto(p);
            det.setCantidadDet(linea.cantidad);
            det.setPrecioUnitarioDet(linea.precioUnitario);
            c.getDetalles().add(det);
            total = total.add(linea.precioUnitario.multiply(BigDecimal.valueOf(linea.cantidad)));
        }
        c.setTotalCom(total);

        c = compraRepository.save(c);

        // Si la compra ingresa como RECIBIDA, actualizar inventario
        if ("RECIBIDA".equalsIgnoreCase(est.getNombreEcom())) {
            for (LineaCompraInput linea : lineas) {
                inventarioService.sumarStock(linea.idProducto, linea.cantidad, linea.precioUnitario);
            }
        }
        return c;
    }

    @Transactional
    public Compra cambiarEstado(Integer idCompra, Integer idEstado) {
        Compra c = compraRepository.findById(idCompra)
                .orElseThrow(() -> new IllegalArgumentException("Compra no encontrado"));
        EstadoCompra e = estadoCompraRepository.findById(idEstado)
                .orElseThrow(() -> new IllegalArgumentException("Estado no valido"));

        boolean eraRecibida = c.getEstadoCompra() != null
                && "RECIBIDA".equalsIgnoreCase(c.getEstadoCompra().getNombreEcom());
        boolean seraRecibida = "RECIBIDA".equalsIgnoreCase(e.getNombreEcom());

        // Una compra ya recibida no puede cambiar de estado: el stock ya se sumo
        // y volver a RECIBIDA lo sumaria otra vez.
        if (eraRecibida && !seraRecibida) {
            throw new IllegalStateException(
                    "La compra ya fue recibida y su stock ya esta en el inventario; no se puede cambiar el estado");
        }

        c.setEstadoCompra(e);
        Compra guardada = compraRepository.save(c);

        // PENDIENTE (u otro) -> RECIBIDA: ingresar al inventario lo comprado
        // (si falla algun producto, @Transactional deshace el cambio de estado)
        if (!eraRecibida && seraRecibida) {
            for (DetalleCompra d : c.getDetalles()) {
                inventarioService.sumarStock(d.getProducto().getIdProductoPro(),
                        d.getCantidadDet(), d.getPrecioUnitarioDet());
            }
        }
        return guardada;
    }
}
