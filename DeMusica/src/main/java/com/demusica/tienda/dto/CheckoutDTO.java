package com.demusica.tienda.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Payload que envia el frontend al confirmar el pedido.
 */
@Getter @Setter
public class CheckoutDTO {

    private List<LineaCarritoDTO> items;

    @Getter @Setter
    public static class LineaCarritoDTO {
        private Integer idProducto;
        private Integer cantidad;
    }
}
