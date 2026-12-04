package com.demusica.tienda.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter @Setter
public class CheckoutRequestDTO {
    private List<CheckoutItemDTO> items;
}
