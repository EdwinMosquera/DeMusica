package com.demusica.tienda.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Respuesta de /api/carrito/estado: dice, producto por producto, si lo que el
 * cliente tiene en el carrito todavia se puede comprar.
 *
 * El carrito vive en el navegador (localStorage), asi que entre que el cliente
 * agrega un producto y paga pueden pasar minutos u horas: otro cliente pudo
 * llevarse las ultimas unidades, o el producto pudo quedar agotado o
 * descontinuado. Este endpoint es el que permite avisarle a tiempo.
 */
public record EstadoCarritoDTO(
        /** Minutos que un producto puede permanecer en el carrito. */
        int minutosVigencia,
        /** True si TODOS los productos del carrito se pueden comprar. */
        boolean todoDisponible,
        List<ItemEstado> items
) {

    public record ItemEstado(
            Integer idProducto,
            String nombre,
            /** Unidades que el cliente tiene en el carrito. */
            int cantidadSolicitada,
            /** Stock activo en este momento. */
            int stockDisponible,
            /** Precio actual, por si cambio desde que lo agrego. */
            BigDecimal precio,
            boolean disponible,
            /** Texto para mostrarle al cliente. */
            String mensaje
    ) {}
}
