package com.demusica.tienda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicación DeMusica.
 * Inicia el servidor embebido Tomcat en el puerto 8080.
 * Acceso: http://localhost:8080
 */
@org.springframework.boot.context.properties.EnableConfigurationProperties(
        com.demusica.tienda.config.PagoConfig.class)
@SpringBootApplication
public class DeMusicaApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeMusicaApplication.class, args);

        System.out.println("\n==========================================");
        System.out.println("  🎵 DeMusica iniciado correctamente");
        System.out.println("  🌐 http://localhost:8080");
        System.out.println("==========================================\n");
    }
}
