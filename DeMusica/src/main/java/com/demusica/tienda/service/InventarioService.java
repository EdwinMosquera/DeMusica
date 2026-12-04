package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.Inventario;
import com.demusica.tienda.model.Producto;
import com.demusica.tienda.repository.InventarioRepository;
import com.demusica.tienda.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Inventario — lógica de negocio */
@Service
public class InventarioService {

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    public int stockDisponible(Integer idProducto) {
        return inventarioRepository.obtenerStockDisponible(idProducto);
    }

    public List<Inventario> listarActivos() {
        return inventarioRepository.findByActivoInvOrderByFechaActualizacionInvDesc("1");
    }

    /** Listar todos los registros */
    public List<Inventario> listarTodos() {
        return inventarioRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Inventario> buscarPorId(Integer id) {
        return inventarioRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public Inventario guardar(Inventario entidad) {
        // Solo se valida si este registro queda ACTIVO: puede haber filas inactivas del mismo producto
        boolean quedaActivo = "S".equals(entidad.getActivoInv()) || "1".equals(entidad.getActivoInv());
        if (quedaActivo && entidad.getProducto() != null) {
            Integer excluir = entidad.getIdInventariosInv() != null ? entidad.getIdInventariosInv() : -1;
            if (inventarioRepository.existsByProducto_IdProductoProAndActivoInvInAndIdInventariosInvNot(
                    entidad.getProducto().getIdProductoPro(), List.of("S", "1"), excluir)) {
                throw new DuplicadoException("Ese producto ya tiene un registro de inventario activo");
            }
        }
        return inventarioRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        inventarioRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return inventarioRepository.existsById(id);
    }

    /** Suma cantidad al stock activo del producto (al recibir compras). */
    @Transactional
    public void sumarStock(Integer idProducto, int cantidad) {
        sumarStock(idProducto, cantidad, null);
    }

    /**
     * Suma cantidad al stock activo del producto y, si el producto todavia no
     * tiene inventario activo, lo crea (es el primer ingreso a la bodega).
     * Equivalente a SP_REGISTRAR_INVENTARIO en la base de datos.
     */
    @Transactional
    public void sumarStock(Integer idProducto, int cantidad, BigDecimal precioCosto) {
        Optional<Inventario> activo = inventarioRepository.findActivoByProducto(idProducto);

        Inventario inv;
        if (activo.isPresent()) {
            inv = activo.get();
            int actual = inv.getStockInv() == null ? 0 : inv.getStockInv();
            inv.setStockInv(actual + cantidad);
        } else {
            Producto p = productoRepository.findById(idProducto)
                    .orElseThrow(() -> new IllegalStateException(
                            "Producto no encontrado: " + idProducto));
            inv = new Inventario();
            inv.setProducto(p);
            inv.setActivoInv("S");
            inv.setStockInv(cantidad);
        }

        if (precioCosto != null) {
            inv.setPrecioCostoInv(precioCosto);
        }
        inv.setFechaActualizacionInv(LocalDate.now());
        inventarioRepository.save(inv);
    }
}
