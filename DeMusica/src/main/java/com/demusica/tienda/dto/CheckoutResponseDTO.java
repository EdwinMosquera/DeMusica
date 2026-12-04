package com.demusica.tienda.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CheckoutResponseDTO {
    private boolean ok;
    private Integer idPedido;
    private String mensaje;
}
