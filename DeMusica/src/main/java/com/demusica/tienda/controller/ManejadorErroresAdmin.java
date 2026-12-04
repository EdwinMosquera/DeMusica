package com.demusica.tienda.controller;

import com.demusica.tienda.exception.DuplicadoException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.net.URI;

/**
 * Convierte los errores de duplicados al guardar en un mensaje claro
 * ("error") y vuelve a la pantalla de origen del panel de administracion.
 */
@ControllerAdvice(assignableTypes = AdminController.class)
public class ManejadorErroresAdmin {

    @ExceptionHandler(DuplicadoException.class)
    public String duplicado(DuplicadoException ex, HttpServletRequest request) {
        return volver(request, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String integridad(DataIntegrityViolationException ex, HttpServletRequest request) {
        return volver(request,
                "No se pudo guardar: ya existe un registro con esos datos o algún valor no es válido.");
    }

    /** Redirige a la pagina de origen (solo rutas /admin) con el mensaje de error. */
    private String volver(HttpServletRequest request, String mensaje) {
        RequestContextUtils.getOutputFlashMap(request).put("error", mensaje);
        String destino = "/admin";
        String referer = request.getHeader("Referer");
        if (referer != null) {
            try {
                String path = URI.create(referer).getRawPath();
                if (path != null && path.startsWith("/admin")) {
                    destino = path;
                }
            } catch (IllegalArgumentException ignored) {
                // Referer mal formado: se usa /admin
            }
        }
        return "redirect:" + destino;
    }
}
