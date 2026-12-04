package com.demusica.tienda.config;

import com.demusica.tienda.service.PermisoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.net.URI;

/**
 * Aplica los permisos de la tabla ACCESOS a cada peticion de /admin/**.
 *
 * Sin esto, SecurityConfig solo revisa el ROL: un EMPLEADO entraba a
 * /admin/categorias/eliminar/3 aunque su perfil solo tuviera consulta.
 * Si falta el permiso, la peticion NO se ejecuta y el usuario vuelve a la
 * pantalla anterior con un mensaje en rojo.
 */
@Component
public class PermisosInterceptor implements HandlerInterceptor {

    @Autowired
    private PermisoService permisoService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {

        String ruta = permisoService.rutaDeUrl(request.getRequestURI());
        if (ruta == null) {
            return true;   // no es una URL del panel
        }

        PermisoService.Tipo tipo = permisoService.tipoDeRequest(request);
        if (permisoService.permite(ruta, tipo)) {
            return true;
        }

        String mensaje = "Tu perfil no tiene permiso para "
                + permisoService.describir(tipo) + " " + ruta;

        String destino = destinoSeguro(request, ruta, tipo);

        FlashMap flash = new FlashMap();
        flash.put("error", mensaje);
        flash.setTargetRequestPath(destino);
        RequestContextUtils.getFlashMapManager(request)
                .saveOutputFlashMap(flash, request, response);

        response.sendRedirect(request.getContextPath() + destino);
        return false;
    }

    /**
     * A donde devolver al usuario: a la pantalla de donde venia si es del panel
     * y no es la que se le acaba de negar; si no, al dashboard.
     */
    private String destinoSeguro(HttpServletRequest request, String ruta,
                                 PermisoService.Tipo tipo) {
        // Si solo le falta el permiso de escritura, puede seguir viendo el listado
        if (tipo != PermisoService.Tipo.CONSULTA
                && permisoService.permite(ruta, PermisoService.Tipo.CONSULTA)) {
            return ruta;
        }
        String referer = request.getHeader("Referer");
        if (referer != null) {
            try {
                String path = URI.create(referer).getRawPath();
                if (path != null && path.startsWith("/admin")
                        && !path.equals(request.getRequestURI())
                        && permisoService.permite(permisoService.rutaDeUrl(path),
                                                  PermisoService.Tipo.CONSULTA)) {
                    return path;
                }
            } catch (IllegalArgumentException ignorado) {
                // referer invalido: se usa el dashboard
            }
        }
        return "/admin";
    }
}
