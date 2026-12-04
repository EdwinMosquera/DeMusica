package com.demusica.tienda.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "tienda.pago")
@Getter @Setter
public class PagoConfig {

    private String titular;
    private String cedula;
    private Bancolombia bancolombia = new Bancolombia();
    private String nequi;
    private String daviplata;
    private Contraentrega contraentrega = new Contraentrega();
    private String whatsapp;

    @Getter @Setter
    public static class Bancolombia {
        private String ahorros;
        private String corriente;
    }
    @Getter @Setter
    public static class Contraentrega {
        private String ciudades;
    }
}
