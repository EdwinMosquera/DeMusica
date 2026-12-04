package com.demusica.tienda.service;

import com.demusica.tienda.model.Acceso;
import com.demusica.tienda.repository.AccesoRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Permisos reales del usuario conectado, leidos de la tabla ACCESOS
 * (perfil + ruta + consulta/insertar/actualizar/eliminar).
 *
 * Hasta ahora la seguridad solo miraba el ROL (SecurityConfig), asi que
 * cualquier EMPLEADO podia entrar a /admin/** y, por ejemplo, eliminar una
 * categoria aunque su perfil solo tuviera permiso de consulta. Este servicio
 * es la fuente unica de verdad y lo usan:
 *   - PermisosInterceptor: bloquea la peticion en el servidor.
 *   - las plantillas (variable "permisos"): esconde los botones.
 *
 * El rol ADMINISTRADOR siempre pasa, para que no pueda quedarse sin acceso
 * al panel por una fila mal configurada en ACCESOS.
 */
@Service
public class PermisoService {

    public enum Tipo { CONSULTA, INSERTAR, ACTUALIZAR, ELIMINAR }

    public static final String ROL_ADMIN = "ADMINISTRADOR";

    /** Segmento de la URL -> ruta registrada en la tabla RUTAS. */
    private static final Map<String, String> ALIAS = Map.of(
            "compra",  "compras",
            "pedido",  "pedidos",
            "factura", "facturas"
    );

    @Autowired
    private AccesoRepository accesoRepository;

    /* ===================== usuario conectado ===================== */

    /** Nombre del rol del usuario conectado (ADMINISTRADOR, EMPLEADO, CLIENTE) o null. */
    public String rolActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        for (GrantedAuthority a : auth.getAuthorities()) {
            String nombre = a.getAuthority();
            if (nombre != null && nombre.startsWith("ROLE_")) {
                return nombre.substring(5).toUpperCase();
            }
        }
        return null;
    }

    public boolean esAdministrador() {
        return ROL_ADMIN.equals(rolActual());
    }

    /* ===================== consulta de permisos ===================== */

    /** Permiso del usuario conectado sobre una ruta del menu. */
    @Transactional(readOnly = true)
    public boolean permite(String ruta, Tipo tipo) {
        String rol = rolActual();
        if (rol == null || ruta == null || tipo == null) {
            return false;
        }
        if (ROL_ADMIN.equals(rol)) {
            return true;
        }

        List<Acceso> accesos = accesoRepository.buscarPorRolYRuta(rol, ruta);
        if (accesos.isEmpty()) {
            // Sin fila en ACCESOS no hay permiso: el acceso se concede
            // explicitamente desde /admin/accesos.
            return false;
        }
        for (Acceso a : accesos) {
            if (concede(a, tipo)) {
                return true;
            }
        }
        return false;
    }

    private boolean concede(Acceso a, Tipo tipo) {
        return switch (tipo) {
            case CONSULTA   -> activo(a.getConsultaAcc());
            case INSERTAR   -> activo(a.getInsertarAcc());
            case ACTUALIZAR -> activo(a.getActualizarAcc());
            case ELIMINAR   -> activo(a.getEliminarAcc());
        };
    }

    private boolean activo(String valor) {
        return valor != null
                && ("S".equalsIgnoreCase(valor.trim()) || "1".equals(valor.trim()));
    }

    /* ===== atajos para las plantillas: ${permisos.eliminar('/admin/categorias')} ===== */
    public boolean consultar(String ruta)  { return permite(ruta, Tipo.CONSULTA);   }
    public boolean insertar(String ruta)   { return permite(ruta, Tipo.INSERTAR);   }
    public boolean actualizar(String ruta) { return permite(ruta, Tipo.ACTUALIZAR); }
    public boolean eliminar(String ruta)   { return permite(ruta, Tipo.ELIMINAR);   }

    /* ===================== traduccion de la peticion ===================== */

    /**
     * Ruta del menu a la que pertenece una URL del panel.
     * /admin                         -> /admin           (Dashboard)
     * /admin/categorias/eliminar/3   -> /admin/categorias
     * /admin/compra/7/estado         -> /admin/compras   (alias)
     */
    public String rutaDeUrl(String path) {
        if (path == null || !path.startsWith("/admin")) {
            return null;
        }
        String resto = path.substring("/admin".length());
        while (resto.startsWith("/")) {
            resto = resto.substring(1);
        }
        if (resto.isEmpty()) {
            return "/admin";
        }
        String seccion = resto.contains("/") ? resto.substring(0, resto.indexOf('/')) : resto;
        seccion = ALIAS.getOrDefault(seccion, seccion);
        return "/admin/" + seccion;
    }

    /**
     * Permiso que exige una peticion:
     *   GET                                   -> CONSULTA
     *   POST .../eliminar/...                  -> ELIMINAR
     *   POST .../actualizar, /activar,
     *        /desactivar, /estado              -> ACTUALIZAR
     *   POST .../guardar con id diligenciado   -> ACTUALIZAR
     *   POST .../guardar sin id                -> INSERTAR
     */
    public Tipo tipoDeRequest(HttpServletRequest request) {
        String metodo = request.getMethod();
        String path   = request.getRequestURI();

        if (!"POST".equalsIgnoreCase(metodo)) {
            // Abrir el formulario de crear o editar ya exige el permiso de escritura,
            // asi el usuario se entera antes de llenarlo.
            if (path.endsWith("/nuevo")) {
                return Tipo.INSERTAR;
            }
            if (path.contains("/editar/")) {
                return Tipo.ACTUALIZAR;
            }
            return Tipo.CONSULTA;
        }
        if (path.contains("/eliminar")) {
            return Tipo.ELIMINAR;
        }
        if (path.contains("/actualizar") || path.contains("/activar")
                || path.contains("/desactivar") || path.endsWith("/estado")) {
            return Tipo.ACTUALIZAR;
        }
        if (path.contains("/guardar")) {
            return traeIdDiligenciado(request) ? Tipo.ACTUALIZAR : Tipo.INSERTAR;
        }
        return Tipo.ACTUALIZAR;
    }

    /** True si el formulario envia algun parametro "id..." con valor: es una edicion. */
    private boolean traeIdDiligenciado(HttpServletRequest request) {
        var nombres = request.getParameterNames();
        while (nombres.hasMoreElements()) {
            String n = nombres.nextElement();
            if (n.toLowerCase().startsWith("id")) {
                String v = request.getParameter(n);
                if (v != null && !v.isBlank()) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Texto para el mensaje de error. */
    public String describir(Tipo tipo) {
        return switch (tipo) {
            case CONSULTA   -> "consultar";
            case INSERTAR   -> "crear registros en";
            case ACTUALIZAR -> "modificar";
            case ELIMINAR   -> "eliminar registros de";
        };
    }
}
