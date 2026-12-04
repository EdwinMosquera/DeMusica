package com.demusica.tienda.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Redes sociales de la tienda, configurables en application.properties:
 *
 *   tienda.redes.facebook=https://facebook.com/demusica
 *   tienda.redes.instagram=https://instagram.com/demusica
 *   tienda.redes.tiktok=
 *   tienda.redes.youtube=
 *   tienda.redes.x=
 *   tienda.redes.correo=contacto@demusica.com
 *
 * Las que se dejen vacias NO se muestran: asi no quedan iconos que no llevan
 * a ninguna parte mientras se abren las cuentas.
 * El WhatsApp no va aqui: ya viene de tienda.pago.whatsapp.
 */
@Configuration
@ConfigurationProperties(prefix = "tienda.redes")
@Getter @Setter
public class RedesConfig {

    private String facebook;
    private String instagram;
    private String tiktok;
    private String youtube;
    private String x;
    private String correo;

    /** Una red lista para pintar: nombre, icono y enlace. */
    public record Red(String nombre, String icono, String url) {}

    /** Solo las redes que tienen direccion configurada, en orden. */
    public List<Red> getActivas() {
        List<Red> activas = new ArrayList<>();
        agregar(activas, "Facebook",  "bi-facebook",  facebook);
        agregar(activas, "Instagram", "bi-instagram", instagram);
        agregar(activas, "TikTok",    "bi-tiktok",    tiktok);
        agregar(activas, "YouTube",   "bi-youtube",   youtube);
        agregar(activas, "X",         "bi-twitter-x", x);
        if (tieneValor(correo)) {
            activas.add(new Red("Correo", "bi-envelope", "mailto:" + correo.trim()));
        }
        return activas;
    }

    public boolean isHayRedes() {
        return !getActivas().isEmpty();
    }

    private void agregar(List<Red> lista, String nombre, String icono, String url) {
        if (tieneValor(url)) {
            lista.add(new Red(nombre, icono, url.trim()));
        }
    }

    private boolean tieneValor(String v) {
        return v != null && !v.isBlank();
    }
}
