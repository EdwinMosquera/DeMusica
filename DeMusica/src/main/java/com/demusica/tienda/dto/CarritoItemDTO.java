package com.demusica.tienda.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter @AllArgsConstructor
public class CarritoItemDTO {
    private Integer idProducto;
    private String nombre;
    private String marca;
    private BigDecimal precio;
    private String imagenUrl;
    private Integer stock;
}
