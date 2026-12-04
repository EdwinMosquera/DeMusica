package com.demusica.tienda.controller;

import com.demusica.tienda.config.CarritoConfig;
import com.demusica.tienda.dto.EstadoCarritoDTO;
import com.demusica.tienda.model.Producto;
import com.demusica.tienda.repository.ProductoRepository;
import com.demusica.tienda.service.InventarioService;
import com.demusica.tienda.service.ProductoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Estado del carrito del cliente.
 *
 * El carrito se guarda en el navegador, asi que el servidor no sabe que tiene
 * cada cliente: el navegador manda su contenido y aqui se responde si cada
 * producto sigue disponible y cuanto stock queda. Con eso la tienda le avisa
 * al cliente ANTES de que intente pagar.
 *
 * No necesita sesion: solo informa stock, que es lo mismo que ya se ve en la
 * ficha del producto.
 */
@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final ProductoRepository productoRepository;
    private final InventarioService inventarioService;
    private final CarritoConfig carritoConfig;

    public CarritoController(ProductoRepository productoRepository,
                             InventarioService inventarioService,
                             CarritoConfig carritoConfig) {
        this.productoRepository = productoRepository;
        this.inventarioService = inventarioService;
        this.carritoConfig = carritoConfig;
    }

    /** Lo que manda el navegador: los productos que tiene en el carrito. */
    public record ItemPedido(Integer idProducto, Integer cantidad) {}
    public record PeticionCarrito(List<ItemPedido> items) {}

    @PostMapping("/estado")
    public ResponseEntity<EstadoCarritoDTO> estado(@RequestBody(required = false) PeticionCarrito peticion) {

        List<EstadoCarritoDTO.ItemEstado> resultado = new ArrayList<>();
        boolean todoDisponible = true;

        List<ItemPedido> items = (peticion == null || peticion.items() == null)
                ? List.of() : peticion.items();

        for (ItemPedido item : items) {
            if (item == null || item.idProducto() == null) {
                continue;
            }
            int cantidad = (item.cantidad() == null || item.cantidad() < 1) ? 1 : item.cantidad();

            Optional<Producto> buscado = productoRepository.findById(item.idProducto());

            // El producto ya no existe en el catalogo
            if (buscado.isEmpty()) {
                todoDisponible = false;
                resultado.add(new EstadoCarritoDTO.ItemEstado(
                        item.idProducto(), "Producto no disponible", cantidad, 0,
                        BigDecimal.ZERO, false,
                        "Este producto ya no esta en el catalogo"));
                continue;
            }

            Producto p = buscado.get();
            int stock = inventarioService.stockDisponible(p.getIdProductoPro());

            // Misma regla que usan el catalogo y el checkout
            String motivo = ProductoService.motivoNoDisponible(p, stock);

            boolean disponible;
            String mensaje;

            if (motivo != null) {
                disponible = false;
                mensaje = motivo;
            } else if (stock < cantidad) {
                disponible = false;
                mensaje = "Solo quedan " + stock + (stock == 1 ? " unidad" : " unidades");
            } else if (stock - cantidad <= 2) {
                disponible = true;
                mensaje = "Ultimas unidades: quedan " + stock;
            } else {
                disponible = true;
                mensaje = "Disponible";
            }

            if (!disponible) {
                todoDisponible = false;
            }

            resultado.add(new EstadoCarritoDTO.ItemEstado(
                    p.getIdProductoPro(), p.getNombrePro(), cantidad, stock,
                    p.getPrecioVentaPro(), disponible, mensaje));
        }

        return ResponseEntity.ok(new EstadoCarritoDTO(
                carritoConfig.getMinutos(), todoDisponible, resultado));
    }
}
