package com.demusica.tienda.controller;

import com.demusica.tienda.config.CarritoConfig;
import com.demusica.tienda.config.PagoConfig;
import com.demusica.tienda.config.RedesConfig;
import com.demusica.tienda.service.PermisoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {

    private final PagoConfig pagoConfig;
    private final CarritoConfig carritoConfig;
    private final RedesConfig redesConfig;
    private final PermisoService permisoService;

    @ModelAttribute("pagoGlobal")
    public PagoConfig pagoGlobal() {
        return pagoConfig;
    }

    /** Reglas del carrito (tiempo de vigencia) para el JavaScript de la tienda. */
    /** Redes sociales de la tienda, para el pie de pagina. */
    @ModelAttribute("redesGlobal")
    public RedesConfig redesGlobal() {
        return redesConfig;
    }

    @ModelAttribute("carritoGlobal")
    public CarritoConfig carritoGlobal() {
        return carritoConfig;
    }

    /**
     * Permisos del usuario conectado, para esconder botones en las plantillas:
     *   th:if="${permisos.eliminar('/admin/categorias')}"
     */
    @ModelAttribute("permisos")
    public PermisoService permisos() {
        return permisoService;
    }
}
