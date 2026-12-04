package com.demusica.tienda.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Reglas del carrito, configurables desde application.properties.
 *
 *   tienda.carrito.minutos=30   -> cuanto tiempo puede quedarse un producto
 *                                  en el carrito antes de salir solo.
 *   tienda.carrito.avisar-minutos=5 -> a partir de cuantos minutos restantes
 *                                  se le avisa al cliente que esta por vencer.
 *
 * No se reserva stock: el producto sigue a la venta para los demas clientes
 * mientras esta en el carrito, por eso hay que avisarle al cliente si todavia
 * queda o no (eso lo responde /api/carrito/estado).
 */
@Configuration
@ConfigurationProperties(prefix = "tienda.carrito")
@Getter @Setter
public class CarritoConfig {

    /** Minutos de vigencia de un producto dentro del carrito. */
    private int minutos = 30;

    /** Minutos restantes a partir de los cuales se avisa que esta por vencer. */
    private int avisarMinutos = 5;
}
