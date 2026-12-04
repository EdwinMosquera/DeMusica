package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.Producto;
import com.demusica.tienda.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Producto — lógica de negocio */
@Service
public class ProductoService {

    /**
     * Motivo por el que un producto NO se puede agregar al carrito,
     * o null si si se puede. Es la regla unica que usan la tienda
     * (catalogo y detalle) y el checkout.
     */
    public static String motivoNoDisponible(com.demusica.tienda.model.Producto p, int stock) {
        String estado = (p != null && p.getEstadoProducto() != null)
                ? p.getEstadoProducto().getNombreEpr() : null;

        if (estado != null && estado.trim().equalsIgnoreCase("DESCONTINUADO")) {
            return "Producto descontinuado: ya no esta disponible para la venta";
        }
        if (estado != null && estado.trim().equalsIgnoreCase("AGOTADO")) {
            return "Producto agotado: no hay unidades disponibles";
        }
        if (stock <= 0) {
            return "Sin unidades disponibles en este momento";
        }
        return null;
    }

    @Autowired
    private ProductoRepository productoRepository;

    /** Listar todos los registros */
    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Producto> buscarPorId(Integer id) {
        return productoRepository.findById(id);
    }

    /**
     * Lanza DuplicadoException si ya existe otro producto con el mismo
     * nombre, marca y modelo (sin distinguir mayusculas).
     */
    public void validarDuplicado(Producto producto) {
        if (producto.getNombrePro() != null) {
            producto.setNombrePro(producto.getNombrePro().trim());
        }
        if (producto.getNombrePro() == null || producto.getMarca() == null || producto.getModelo() == null) {
            return; // los campos obligatorios los valida la base de datos
        }
        Integer excluir = producto.getIdProductoPro() != null ? producto.getIdProductoPro() : -1;
        if (productoRepository.existeDuplicado(producto.getNombrePro(),
                producto.getMarca().getIdMarcaMar(),
                producto.getModelo().getIdModeloMod(), excluir)) {
            throw new DuplicadoException("Ya existe un producto '" + producto.getNombrePro()
                    + "' con esa marca y ese modelo. Si son más unidades, súmalas al inventario.");
        }
    }

    /** Guardar o actualizar un registro */
    public Producto guardar(Producto producto) {
        validarDuplicado(producto);
        return productoRepository.save(producto);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        productoRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return productoRepository.existsById(id);
    }

    public List<Producto> listarPorCategoria(Integer idCategoria) {
        return productoRepository.findByCategoria_IdCategoriaCat(idCategoria);
    }
}
