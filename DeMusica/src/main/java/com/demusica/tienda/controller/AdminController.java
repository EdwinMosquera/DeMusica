package com.demusica.tienda.controller;

import com.demusica.tienda.dto.RegistroClienteDTO;
import com.demusica.tienda.dto.RegistroEmpleadoDTO;
import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.*;
import com.demusica.tienda.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Controlador unificado del panel administrativo. Cada modulo del modelo
 * relacional tiene su seccion: productos, categorias, marcas, modelos,
 * proveedores, inventario, compras, pedidos, facturas, empleados, clientes y auditoria.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProductoService productoService;
    private final RecuperacionService recuperacionService;
    private final InventarioService inventarioService;
    private final EmpleadoService empleadoService;
    private final ClienteService clienteService;
    private final PedidoService pedidoService;
    private final FacturaService facturaService;
    private final CompraService compraService;
    private final AuthService authService;
    private final CategoriaService categoriaService;
    private final MarcaService marcaService; ;
    private final ModeloService modeloService; ;
    private final EstadoProductoService estadoProductoService; ;
    private final ProveedorService proveedorService;
    private final EstadoCompraService estadoCompraService;
    private final EstadoPedidoService estadoPedidoService;
    private final DetallePedidoService detallePedidoService;
    private final RolService rolService;
    private final PersonaService personaService;
    private final RutaService rutaService;
    private final AccesoService accesoService;
    private final PerfilService perfilService;

    // ===================== DASHBOARD =====================
    @GetMapping
    public String dashboard(Model m) {
        // -------- KPIs principales --------
        int totalProductos   = productoService.listarTodos().size();
        int totalClientes    = clienteService.listarTodos().size();
        int totalProveedores = proveedorService.listarTodos().size();

        List<Pedido> todosPedidos = pedidoService.listarTodos();
        int totalPedidos = todosPedidos.size();

        // Stock total = suma de stock de todos los inventarios activos
        List<Inventario> inventarios = inventarioService.listarTodos();
        int totalStock = inventarios.stream()
                .filter(i -> "1".equalsIgnoreCase(i.getActivoInv()) || "S".equalsIgnoreCase(i.getActivoInv()))
                .mapToInt(i -> i.getStockInv() == null ? 0 : i.getStockInv())
                .sum();
        // Si no se marcaron activos, usar el total bruto para no mostrar 0
        if (totalStock == 0) {
            totalStock = inventarios.stream()
                    .mapToInt(i -> i.getStockInv() == null ? 0 : i.getStockInv()).sum();
        }

        // Facturado = suma de totales de todas las facturas
        BigDecimal totalFacturado = facturaService.listarTodos().stream()
                .map(Factura::getTotalFac)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // Version corta para el KPI (ej. $5.9k, $1.2M)
        String facturadoCorto = formatearMonto(totalFacturado);

        // -------- Últimos 5 pedidos --------
        List<Pedido> ultimosPedidos = todosPedidos.stream()
                .sorted(Comparator.comparing(
                        (Pedido p) -> p.getFechaPed() == null ? LocalDate.MIN : p.getFechaPed())
                        .reversed())
                .limit(5)
                .collect(Collectors.toList());

        // -------- Productos con bajo stock (<=5) --------
        // Construimos una lista de mapas con nombre y stock para facilitar el render.
        List<Map<String, Object>> bajoStock = new ArrayList<>();
        for (Inventario inv : inventarios) {
            int stock = inv.getStockInv() == null ? 0 : inv.getStockInv();
            if (stock <= 5 && inv.getProducto() != null) {
                Map<String, Object> fila = new HashMap<>();
                fila.put("nombre", inv.getProducto().getNombrePro());
                fila.put("stock", stock);
                fila.put("agotado", stock == 0);
                bajoStock.add(fila);
            }
        }
        bajoStock.sort(Comparator.comparingInt(r -> (int) r.get("stock")));
        if (bajoStock.size() > 5) {
            bajoStock = bajoStock.subList(0, 5);
        }

        // -------- Cargar al modelo --------
        m.addAttribute("titulo", "Panel de administracion");
        m.addAttribute("totalProductos",   totalProductos);
        m.addAttribute("totalStock",       totalStock);
        m.addAttribute("totalPedidos",     totalPedidos);
        m.addAttribute("totalFacturado",   totalFacturado);
        m.addAttribute("facturadoCorto",   facturadoCorto);
        m.addAttribute("totalClientes",    totalClientes);
        m.addAttribute("totalProveedores", totalProveedores);
        m.addAttribute("ultimosPedidos",   ultimosPedidos);
        m.addAttribute("bajoStock",        bajoStock);
        m.addAttribute("fechaHoy",         LocalDate.now());
        return "admin/dashboard";
    }

    // ===================== PRODUCTOS =====================

    @GetMapping("/productos")
    public String productosLista(Model m) {
        m.addAttribute("productos", productoService.listarTodos());
        m.addAttribute("titulo", "Productos");
        return "admin/productos/lista";
    }

    @GetMapping("/productos/nuevo")
    public String productoNuevo(Model m) {
        cargarCombosProducto(m);
        m.addAttribute("producto", new Producto());
        m.addAttribute("titulo", "Nuevo producto");
        return "admin/productos/formulario";
    }

    @GetMapping("/productos/editar/{id}")
    public String productoEditar(@PathVariable Integer id, Model m) {
        cargarCombosProducto(m);
        Optional<Producto> optionalProducto = productoService.buscarPorId(id);
        Producto producto = optionalProducto.get();
        m.addAttribute("producto", producto);
        m.addAttribute("titulo", "Editar producto");
        return "admin/productos/formulario";
    }

    @PostMapping("/productos/guardar")
    public String productoGuardar(
            @ModelAttribute Producto producto,
            @RequestParam("imagenFile") MultipartFile archivo, RedirectAttributes ra) {
        try {

            // Valida duplicados antes de copiar la imagen al disco
            productoService.validarDuplicado(producto);

            if (!archivo.isEmpty()) {

                String nombreArchivo = UUID.randomUUID()
                        + "_" + archivo.getOriginalFilename();

                Path ruta = Paths.get("uploads/productos/")
                        .resolve(nombreArchivo)
                        .toAbsolutePath();

                Files.createDirectories(ruta.getParent());

                Files.copy(
                        archivo.getInputStream(),
                        ruta,
                        StandardCopyOption.REPLACE_EXISTING
                );

                producto.setImagenUrlPro(nombreArchivo);
            }

            productoService.guardar(producto);
            ra.addFlashAttribute("mensaje", "Producto guardado correctamente");
        } catch (DuplicadoException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            ra.addFlashAttribute("error", "No se pudo guardar el producto");
        }

        return "redirect:/admin/productos";
    }

    @PostMapping("/productos/eliminar/{id}")
    public String productoEliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            productoService.eliminar(id);
            ra.addFlashAttribute("mensaje", "Producto eliminado");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "No se pudo eliminar (puede tener pedidos asociados)");
        }
        return "redirect:/admin/productos";
    }

    private void cargarCombosProducto(Model m) {
        m.addAttribute("categorias", categoriaService.listarTodos());
        m.addAttribute("marcas", marcaService.listarTodos());
        m.addAttribute("modelos", modeloService.listarTodos());
        m.addAttribute("estados", estadoProductoService.listarTodos());
    }

    // ===================== CATEGORIAS =====================
    @GetMapping("/categorias")
    public String categorias(Model m) {
        m.addAttribute("categorias", categoriaService.listarTodos());
        m.addAttribute("nueva", new Categoria());
        m.addAttribute("titulo", "Categorias");
        return "admin/categorias";
    }

    @PostMapping("/categorias/guardar")
    public String categoriaGuardar(@ModelAttribute Categoria categoria, RedirectAttributes ra) {
        categoriaService.guardar(categoria);
        ra.addFlashAttribute("mensaje", "Categoria guardada");
        return "redirect:/admin/categorias";
    }

    @PostMapping("/categorias/eliminar/{id}")
    public String categoriaEliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try { categoriaService.eliminar(id); ra.addFlashAttribute("mensaje", "Categoria eliminada"); }
        catch (Exception e) { ra.addFlashAttribute("error", "No se puede eliminar"); }
        return "redirect:/admin/categorias";
    }

    // ===================== MARCAS =====================
    @GetMapping("/marcas")
    public String marcas(Model m) {
        m.addAttribute("marcas", marcaService.listarTodos());
        m.addAttribute("nueva", new Marca());
        m.addAttribute("titulo", "Marcas");
        return "admin/marcas";
    }

    @PostMapping("/marcas/guardar")
    public String marcaGuardar(@ModelAttribute Marca marca, RedirectAttributes ra) {
        marcaService.guardar(marca);
        ra.addFlashAttribute("mensaje", "Marca guardada");
        return "redirect:/admin/marcas";
    }

    @PostMapping("/marcas/eliminar/{id}")
    public String marcaEliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try { marcaService.eliminar(id); ra.addFlashAttribute("mensaje", "Marca eliminada"); }
        catch (Exception e) { ra.addFlashAttribute("error", "No se puede eliminar"); }
        return "redirect:/admin/marcas";
    }

    // ===================== MODELOS =====================
    @GetMapping("/modelos")
    public String modelos(Model m) {
        m.addAttribute("modelos", modeloService.listarTodos());
        m.addAttribute("nuevo", new Modelo());
        m.addAttribute("titulo", "Modelos");
        return "admin/modelos";
    }

    @PostMapping("/modelos/guardar")
    public String modeloGuardar(@ModelAttribute Modelo modelo, RedirectAttributes ra) {
        modeloService.guardar(modelo);
        ra.addFlashAttribute("mensaje", "Modelo guardado");
        return "redirect:/admin/modelos";
    }

    @PostMapping("/modelos/eliminar/{id}")
    public String modeloEliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try { modeloService.eliminar(id); ra.addFlashAttribute("mensaje", "Modelo eliminado"); }
        catch (Exception e) { ra.addFlashAttribute("error", "No se puede eliminar"); }
        return "redirect:/admin/modelos";
    }


    // ============================================================
    //                       S I S T E M A
    //   Roles, Perfiles, Rutas, Accesos y estados (pedido,
    //   producto y compra). Control de acceso y catalogos de estado.
    // ============================================================

    // ===================== ROLES =====================
    @GetMapping("/roles")
    public String roles(Model m) {
        m.addAttribute("roles", rolService.listarTodos());
        m.addAttribute("nuevo", new Rol());
        m.addAttribute("titulo", "Roles");
        return "admin/sistema/roles";
    }

    @PostMapping("/roles/guardar")
    public String rolGuardar(@ModelAttribute Rol rol, RedirectAttributes ra) {
        rolService.guardar(rol);
        ra.addFlashAttribute("mensaje", "Rol guardado");
        return "redirect:/admin/roles";
    }

    @PostMapping("/roles/eliminar/{id}")
    public String rolEliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try { rolService.eliminar(id); ra.addFlashAttribute("mensaje", "Rol eliminado"); }
        catch (Exception e) { ra.addFlashAttribute("error", "No se puede eliminar (esta en uso)"); }
        return "redirect:/admin/roles";
    }

    // ===================== PERFILES =====================
    @GetMapping("/perfiles")
    public String perfiles(Model m) {
        m.addAttribute("perfiles", perfilService.listarTodos());
        m.addAttribute("roles", rolService.listarTodos());
        m.addAttribute("titulo", "Perfiles");
        return "admin/sistema/perfiles";
    }

    @PostMapping("/perfiles/guardar")
    public String perfilGuardar(@RequestParam(required = false) Integer idPerfilPer,
                                @RequestParam String nombrePer,
                                @RequestParam Integer idRol,
                                RedirectAttributes ra) {
        Perfil p = (idPerfilPer != null)
                ? perfilService.buscarPorId(idPerfilPer).orElse(new Perfil())
                : new Perfil();
        p.setNombrePer(nombrePer);
        rolService.buscarPorId(idRol).ifPresent(p::setRol);
        perfilService.guardar(p);
        ra.addFlashAttribute("mensaje", "Perfil guardado");
        return "redirect:/admin/perfiles";
    }

    @PostMapping("/perfiles/eliminar/{id}")
    public String perfilEliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try { perfilService.eliminar(id); ra.addFlashAttribute("mensaje", "Perfil eliminado"); }
        catch (Exception e) { ra.addFlashAttribute("error", "No se puede eliminar (esta en uso)"); }
        return "redirect:/admin/perfiles";
    }

    // ===================== RUTAS =====================
    @GetMapping("/rutas")
    public String rutas(Model m) {
        m.addAttribute("rutas", rutaService.listarTodos());
        m.addAttribute("titulo", "Rutas");
        return "admin/sistema/rutas";
    }

    @PostMapping("/rutas/guardar")
    public String rutaGuardar(@RequestParam(required = false) Integer idRutasRut,
                              @RequestParam String tituloRut,
                              @RequestParam(required = false) String rutaRut,
                              @RequestParam(required = false) String nodoRut,
                              @RequestParam(required = false) String padreRut,
                              @RequestParam(required = false) Integer idRutaPadre,
                              RedirectAttributes ra) {
        Ruta r = (idRutasRut != null)
                ? rutaService.buscarPorId(idRutasRut).orElse(new Ruta())
                : new Ruta();
        r.setTituloRut(tituloRut);
        r.setRutaRut(rutaRut);
        r.setNodoRut(nodoRut);
        r.setPadreRut(padreRut);
        if (idRutaPadre != null) {
            rutaService.buscarPorId(idRutaPadre).ifPresent(r::setRutaPadre);
        } else {
            r.setRutaPadre(null);
        }
        rutaService.guardar(r);
        ra.addFlashAttribute("mensaje", "Ruta guardada");
        return "redirect:/admin/rutas";
    }

    @PostMapping("/rutas/eliminar/{id}")
    public String rutaEliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try { rutaService.eliminar(id); ra.addFlashAttribute("mensaje", "Ruta eliminada"); }
        catch (Exception e) { ra.addFlashAttribute("error", "No se puede eliminar (esta en uso)"); }
        return "redirect:/admin/rutas";
    }

    // ===================== ACCESOS =====================
    @GetMapping("/accesos")
    public String accesos(Model m) {
        m.addAttribute("accesos", accesoService.listarTodos());
        m.addAttribute("perfiles", perfilService.listarTodos());
        m.addAttribute("rutas", rutaService.listarTodos());
        m.addAttribute("titulo", "Accesos");
        return "admin/sistema/accesos";
    }

    @PostMapping("/accesos/guardar")
    public String accesoGuardar(@RequestParam(required = false) Integer idAccesoAcc,
                                @RequestParam Integer idPerfil,
                                @RequestParam Integer idRuta,
                                @RequestParam(required = false, defaultValue = "N") String consultaAcc,
                                @RequestParam(required = false, defaultValue = "N") String insertarAcc,
                                @RequestParam(required = false, defaultValue = "N") String actualizarAcc,
                                @RequestParam(required = false, defaultValue = "N") String eliminarAcc,
                                RedirectAttributes ra) {
        Acceso a = (idAccesoAcc != null)
                ? accesoService.buscarPorId(idAccesoAcc).orElse(new Acceso())
                : new Acceso();
        a.setConsultaAcc(consultaAcc);
        a.setInsertarAcc(insertarAcc);
        a.setActualizarAcc(actualizarAcc);
        a.setEliminarAcc(eliminarAcc);
        perfilService.buscarPorId(idPerfil).ifPresent(a::setPerfil);
        rutaService.buscarPorId(idRuta).ifPresent(a::setRuta);
        accesoService.guardar(a);
        ra.addFlashAttribute("mensaje", "Acceso guardado");
        return "redirect:/admin/accesos";
    }

    @PostMapping("/accesos/eliminar/{id}")
    public String accesoEliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try { accesoService.eliminar(id); ra.addFlashAttribute("mensaje", "Acceso eliminado"); }
        catch (Exception e) { ra.addFlashAttribute("error", "No se puede eliminar"); }
        return "redirect:/admin/accesos";
    }

    // ===================== ESTADOS DE PEDIDO =====================
    @GetMapping("/estados-pedido")
    public String estadosPedido(Model m) {
        m.addAttribute("estados", estadoPedidoService.listarTodos());
        m.addAttribute("nuevo", new EstadoPedido());
        m.addAttribute("titulo", "Estados de pedido");
        return "admin/sistema/estados-pedido";
    }

    @PostMapping("/estados-pedido/guardar")
    public String estadoPedidoGuardar(@ModelAttribute EstadoPedido estado, RedirectAttributes ra) {
        estadoPedidoService.guardar(estado);
        ra.addFlashAttribute("mensaje", "Estado de pedido guardado");
        return "redirect:/admin/estados-pedido";
    }

    @PostMapping("/estados-pedido/eliminar/{id}")
    public String estadoPedidoEliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try { estadoPedidoService.eliminar(id); ra.addFlashAttribute("mensaje", "Estado eliminado"); }
        catch (Exception e) { ra.addFlashAttribute("error", "No se puede eliminar (esta en uso)"); }
        return "redirect:/admin/estados-pedido";
    }

    // ===================== ESTADOS DE PRODUCTO =====================
    @GetMapping("/estados-producto")
    public String estadosProducto(Model m) {
        m.addAttribute("estados", estadoProductoService.listarTodos());
        m.addAttribute("nuevo", new EstadoProducto());
        m.addAttribute("titulo", "Estados de producto");
        return "admin/sistema/estados-producto";
    }

    @PostMapping("/estados-producto/guardar")
    public String estadoProductoGuardar(@ModelAttribute EstadoProducto estado, RedirectAttributes ra) {
        estadoProductoService.guardar(estado);
        ra.addFlashAttribute("mensaje", "Estado de producto guardado");
        return "redirect:/admin/estados-producto";
    }

    @PostMapping("/estados-producto/eliminar/{id}")
    public String estadoProductoEliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try { estadoProductoService.eliminar(id); ra.addFlashAttribute("mensaje", "Estado eliminado"); }
        catch (Exception e) { ra.addFlashAttribute("error", "No se puede eliminar (esta en uso)"); }
        return "redirect:/admin/estados-producto";
    }

    // ===================== ESTADOS DE COMPRA =====================
    @GetMapping("/estados-compra")
    public String estadosCompra(Model m) {
        m.addAttribute("estados", estadoCompraService.listarTodos());
        m.addAttribute("nuevo", new EstadoCompra());
        m.addAttribute("titulo", "Estados de compra");
        return "admin/sistema/estados-compra";
    }

    @PostMapping("/estados-compra/guardar")
    public String estadoCompraGuardar(@ModelAttribute EstadoCompra estado, RedirectAttributes ra) {
        estadoCompraService.guardar(estado);
        ra.addFlashAttribute("mensaje", "Estado de compra guardado");
        return "redirect:/admin/estados-compra";
    }

    @PostMapping("/estados-compra/eliminar/{id}")
    public String estadoCompraEliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try { estadoCompraService.eliminar(id); ra.addFlashAttribute("mensaje", "Estado eliminado"); }
        catch (Exception e) { ra.addFlashAttribute("error", "No se puede eliminar (esta en uso)"); }
        return "redirect:/admin/estados-compra";
    }

    // ===================== PROVEEDORES =====================
    @GetMapping("/proveedores")
    public String proveedores(Model m) {
        m.addAttribute("proveedores", proveedorService.listarTodos());
        m.addAttribute("nuevo", new Proveedor());
        m.addAttribute("titulo", "Proveedores");
        return "admin/proveedores";
    }

    @PostMapping("/proveedores/guardar")
    public String proveedorGuardar(@ModelAttribute Proveedor proveedor, RedirectAttributes ra) {
        proveedorService.crear(proveedor);
        ra.addFlashAttribute("mensaje", "Proveedor guardado");
        return "redirect:/admin/proveedores";
    }

    @PostMapping("/proveedores/eliminar/{nit}")
    public String proveedorEliminar(@PathVariable String nit, RedirectAttributes ra) {
        try { proveedorService.eliminar(nit); ra.addFlashAttribute("mensaje", "Proveedor eliminado"); }
        catch (Exception e) { ra.addFlashAttribute("error", "No se puede eliminar"); }
        return "redirect:/admin/proveedores";
    }

    // ===================== INVENTARIO =====================
    @GetMapping("/inventario")
    public String inventario(Model m) {
        m.addAttribute("inventarios", inventarioService.listarTodos());
        m.addAttribute("titulo", "Inventario");
        return "admin/inventario";
    }

    @PostMapping("/inventario/ajustar")
    public String inventarioAjustar(@RequestParam Integer idInventario,
                                    @RequestParam Integer nuevoStock,
                                    RedirectAttributes ra) {
        Optional<Inventario> inv = inventarioService.buscarPorId(idInventario);

        if (inv.isEmpty()) {
            ra.addFlashAttribute("error", "Inventario no encontrado");
            return "redirect:/admin/inventario";
        }

        inv.get().setStockInv(nuevoStock);
        inventarioService.guardar(inv.get());
        ra.addFlashAttribute("mensaje", "Stock actualizado");

        return "redirect:/admin/inventario";
    }

    // ===================== COMPRAS =====================
    @GetMapping("/compras")
    public String compras(Model m) {
        m.addAttribute("compras", compraService.listarTodos());
        m.addAttribute("titulo", "Compras a proveedores");
        return "admin/compras/lista";
    }

    @GetMapping("/compras/nueva")
    public String compraNueva(Model m) {
        m.addAttribute("proveedores", proveedorService.listarTodos());
        m.addAttribute("productos", productoService.listarTodos());
        m.addAttribute("estados", estadoCompraService.listarTodos());
        m.addAttribute("empleados", empleadoService.listarTodos());
        m.addAttribute("titulo", "Nueva compra");
        return "admin/compras/nueva";
    }

    @PostMapping("/compras/guardar")
    public String compraGuardar(@RequestParam String docEmpleado,
                                @RequestParam String nitProveedor,
                                @RequestParam Integer idEstado,
                                @RequestParam List<Integer>     idProductos,
                                @RequestParam List<Integer>     cantidades,
                                @RequestParam List<BigDecimal>  preciosUnitarios,
                                RedirectAttributes ra) {
        try {
            List<CompraService.LineaCompraInput> lineas = new java.util.ArrayList<>();
            for (int i = 0; i < idProductos.size(); i++) {
                lineas.add(new CompraService.LineaCompraInput(
                    idProductos.get(i), cantidades.get(i), preciosUnitarios.get(i)));
            }
            compraService.crearCompra(docEmpleado, nitProveedor, idEstado, lineas);
            ra.addFlashAttribute("mensaje", "Compra registrada correctamente");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/compras";
    }

    @GetMapping("/compras/{id}")
    public String compraDetalle(@PathVariable Integer id, Model m) {
        Optional<Compra> compra = compraService.buscarPorId(id);
        Compra comp = compra.get();
        m.addAttribute("compra", comp);
        m.addAttribute("estados", estadoCompraService.listarTodos());
        m.addAttribute("titulo", "Detalle de compra");
        return "admin/compras/detalle";
    }

    @PostMapping("/compra/{id}/estado")
    public String compraCambiarEstado(@PathVariable Integer id,
                                      @RequestParam Integer idEstado,
                                      RedirectAttributes ra) {
        try {
            compraService.cambiarEstado(id, idEstado);
            ra.addFlashAttribute("mensaje", "Estado actualizado");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/compras/" + id;
    }

    // ===================== PEDIDOS =====================
    @GetMapping("/pedidos")
    public String pedidos(Model m) {
        m.addAttribute("pedidos", pedidoService.listarTodos());
        m.addAttribute("estados", estadoPedidoService.listarTodos());
        m.addAttribute("titulo", "Pedidos");
        return "admin/pedidos/lista";
    }

    @GetMapping("/pedidos/{id}")
    public String pedidoDetalle(@PathVariable Integer id, Model m) {
        Optional<Pedido> pedido = pedidoService.buscarPorId(id);
        Pedido detalle = pedido.get();
        m.addAttribute("pedido", detalle);
        m.addAttribute("estados", estadoPedidoService.listarTodos());
        m.addAttribute("titulo", "Detalle de pedido");
        return "admin/pedidos/detalle";
    }

    @PostMapping("/pedidos/{id}/estado")
    public String pedidoCambiarEstado(@PathVariable Integer id,
                                      @RequestParam Integer idEstado,
                                      RedirectAttributes ra) {
        try {
            pedidoService.cambiarEstado(id, idEstado);
            ra.addFlashAttribute("mensaje", "Estado actualizado");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/pedidos/" + id;
    }

    // ===================== FACTURAS =====================
    @GetMapping("/facturas")
    public String facturas(Model m) {
        m.addAttribute("facturas", facturaService.listarTodos());
        m.addAttribute("titulo", "Facturas");
        return "admin/facturas";
    }

    // ===================== EMPLEADOS =====================
    @GetMapping("/empleados")
    public String empleados(Model m) {
        m.addAttribute("empleados", empleadoService.listarTodos());
        m.addAttribute("titulo", "Empleados");
        return "admin/empleados/lista";
    }

    @GetMapping("/empleados/nuevo")
    public String empleadoNuevo(Model m) {
        m.addAttribute("registro", new RegistroEmpleadoDTO());
        m.addAttribute("titulo", "Nuevo empleado");
        return "admin/empleados/formulario";
    }

    @PostMapping("/empleados/guardar")
    public String empleadoGuardar(@ModelAttribute("registro") RegistroEmpleadoDTO dto,
                                  RedirectAttributes ra, Model m) {
        try {
            authService.registrarEmpleado(dto);
            ra.addFlashAttribute("mensaje", "Empleado creado correctamente");
            return "redirect:/admin/empleados";
        } catch (Exception ex) {
            m.addAttribute("error", ex.getMessage());
            m.addAttribute("registro", dto);
            m.addAttribute("titulo", "Nuevo empleado");
            return "admin/empleados/formulario";
        }
    }

    @PostMapping("/empleados/desactivar/{doc}")
    public String empleadoDesactivar(@PathVariable String doc, RedirectAttributes ra) {
        empleadoService.desactivar(doc);
        ra.addFlashAttribute("mensaje", "Empleado desactivado");
        return "redirect:/admin/empleados";
    }

    @PostMapping("/empleados/activar/{doc}")
    public String empleadoActivar(@PathVariable String doc, RedirectAttributes ra) {
        empleadoService.activar(doc);
        ra.addFlashAttribute("mensaje", "Empleado activado");
        return "redirect:/admin/empleados";
    }

    /**
     * Restablece la contrasena de un empleado que la olvido: genera una clave
     * temporal y se la muestra UNA sola vez al administrador para que se la
     * entregue. El empleado deberia cambiarla al entrar, en
     * Mi cuenta > Cambiar contrasena.
     */
    @PostMapping("/empleados/clave/{doc}")
    public String empleadoRestablecerClave(@PathVariable String doc, RedirectAttributes ra) {
        try {
            Optional<Empleado> opt = empleadoService.buscarPorId(doc);
            if (opt.isEmpty()) {
                ra.addFlashAttribute("error", "Empleado no encontrado");
                return "redirect:/admin/empleados";
            }
            Persona persona = opt.get().getPersona();
            String temporal = recuperacionService.generarClaveTemporal(persona.getIdPersonaPerso());
            ra.addFlashAttribute("mensaje",
                    "Contrasena temporal de " + persona.getNombrePerso() + ": " + temporal
                            + "   (anotala: no se vuelve a mostrar)");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/empleados";
    }

    @GetMapping("/empleados/editar/{doc}")
    public String empleadoEditar(@PathVariable String doc, Model m, RedirectAttributes ra) {
        Optional<Empleado> opt = empleadoService.buscarPorId(doc);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("error", "Empleado no encontrado");
            return "redirect:/admin/empleados";
        }
        m.addAttribute("empleado", opt.get());
        m.addAttribute("titulo", "Editar empleado");
        return "admin/empleados/editar";
    }

    @PostMapping("/empleados/actualizar/{doc}")
    public String empleadoActualizar(@PathVariable String doc,
                                     @RequestParam String nombre,
                                     @RequestParam String apellido1,
                                     @RequestParam(required = false) String apellido2,
                                     @RequestParam String correo,
                                     @RequestParam(required = false) Long telefono,
                                     @RequestParam Integer idRol,
                                     @RequestParam(required = false) String activoEmp,
                                     RedirectAttributes ra) {
        Optional<Empleado> opt = empleadoService.buscarPorId(doc);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("error", "Empleado no encontrado");
            return "redirect:/admin/empleados";
        }
        try {
            Empleado emp = opt.get();
            Persona p = emp.getPersona();
            p.setNombrePerso(nombre);
            p.setApellido1Perso(apellido1);
            p.setApellido2Perso(apellido2);
            p.setCorreoPerso(correo);
            p.setTelefonoPerso(telefono);

            // Cambio de rol (validar que sea ADMIN o EMPLEADO)
            Rol rol = rolService.buscarPorId(idRol)
                    .orElseThrow(() -> new IllegalArgumentException("Rol no valido"));
            String nombreRol = rol.getNombreRol().toUpperCase();
            if (!nombreRol.equals("ADMINISTRADOR") && !nombreRol.equals("EMPLEADO")) {
                throw new IllegalArgumentException("Rol no aplicable a empleados");
            }
            emp.setRol(rol);

            // Activo / Inactivo: un empleado inactivo no puede iniciar sesion
            if (activoEmp != null && !activoEmp.isBlank()) {
                if (!activoEmp.equals("1") && !activoEmp.equals("0")) {
                    throw new IllegalArgumentException("Estado de empleado no valido");
                }
                emp.setActivoEmp(activoEmp);
            }

            empleadoService.guardar(emp);  // cascade actualiza Persona si la relación lo permite
            ra.addFlashAttribute("mensaje", "Empleado actualizado correctamente");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/empleados";
    }
    // ===================== HELPERS PRIVADOS =====================

    /** Convierte un BigDecimal a una cadena compacta tipo "$5.9k" o "$1.2M". */
    private String formatearMonto(BigDecimal monto) {
        if (monto == null) return "$0";
        java.math.BigDecimal mil    = new java.math.BigDecimal("1000");
        java.math.BigDecimal millon = new java.math.BigDecimal("1000000");
        if (monto.compareTo(millon) >= 0) {
            return "$" + monto.divide(millon, 1, java.math.RoundingMode.HALF_UP)
                              .stripTrailingZeros().toPlainString() + "M";
        } else if (monto.compareTo(mil) >= 0) {
            return "$" + monto.divide(mil, 1, java.math.RoundingMode.HALF_UP)
                              .stripTrailingZeros().toPlainString() + "k";
        } else {
            return "$" + monto.setScale(0, java.math.RoundingMode.HALF_UP).toPlainString();
        }
    }

    // ===================== CLIENTES =====================
    @GetMapping("/clientes")
    public String clientes(Model m) {
        m.addAttribute("clientes", clienteService.listarTodos());
        m.addAttribute("titulo", "Clientes");
        return "admin/clientes/lista";
    }

    /** Restablece la contrasena de un cliente (misma idea que en empleados). */
    @PostMapping("/clientes/clave/{doc}")
    public String clienteRestablecerClave(@PathVariable String doc, RedirectAttributes ra) {
        try {
            Optional<Cliente> opt = clienteService.buscarPorId(doc);
            if (opt.isEmpty()) {
                ra.addFlashAttribute("error", "Cliente no encontrado");
                return "redirect:/admin/clientes";
            }
            Persona persona = opt.get().getPersona();
            String temporal = recuperacionService.generarClaveTemporal(persona.getIdPersonaPerso());
            ra.addFlashAttribute("mensaje",
                    "Contrasena temporal de " + persona.getNombrePerso() + ": " + temporal
                            + "   (anotala: no se vuelve a mostrar)");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/clientes";
    }

    @GetMapping("/clientes/nuevo")
    public String clienteNuevo(Model m) {
        m.addAttribute("registro", new RegistroClienteDTO());
        m.addAttribute("titulo", "Nuevo cliente");
        return "admin/clientes/formulario";
    }

    @PostMapping("/clientes/guardar")
    public String clienteGuardar(@ModelAttribute("registro") RegistroClienteDTO dto,
                                 RedirectAttributes ra, Model m) {
        try {
            authService.registrarCliente(dto);
            ra.addFlashAttribute("mensaje", "Cliente creado correctamente");
            return "redirect:/admin/clientes";
        } catch (Exception ex) {
            m.addAttribute("error", ex.getMessage());
            m.addAttribute("registro", dto);
            m.addAttribute("titulo", "Nuevo cliente");
            return "admin/clientes/formulario";
        }
    }

    @GetMapping("/clientes/editar/{doc}")
    public String clienteEditar(@PathVariable String doc, Model m, RedirectAttributes ra) {
        Optional<Cliente> opt = clienteService.buscarPorId(doc);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("error", "Cliente no encontrado");
            return "redirect:/admin/clientes";
        }
        m.addAttribute("cliente", opt.get());
        m.addAttribute("titulo", "Editar cliente");
        return "admin/clientes/editar";
    }

    @PostMapping("/clientes/actualizar/{doc}")
    public String clienteActualizar(@PathVariable String doc,
                                    @RequestParam String nombre,
                                    @RequestParam String apellido1,
                                    @RequestParam(required = false) String apellido2,
                                    @RequestParam String correo,
                                    @RequestParam(required = false) Long telefono,
                                    @RequestParam(required = false) String direccion,
                                    RedirectAttributes ra) {
        Optional<Cliente> opt = clienteService.buscarPorId(doc);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("error", "Cliente no encontrado");
            return "redirect:/admin/clientes";
        }
        try {
            Cliente cli = opt.get();
            Persona p = cli.getPersona();

            // Validar que el correo no este siendo usado por otra persona
            if (!p.getCorreoPerso().equalsIgnoreCase(correo)) {
                personaService.buscarPorCorreo(correo).ifPresent(otra -> {
                    if (!otra.getIdPersonaPerso().equals(p.getIdPersonaPerso())) {
                        throw new IllegalArgumentException(
                                "Ese correo ya esta registrado por otra persona");
                    }
                });
            }

            p.setNombrePerso(nombre);
            p.setApellido1Perso(apellido1);
            p.setApellido2Perso(apellido2);
            p.setCorreoPerso(correo);
            p.setTelefonoPerso(telefono);

            cli.setDireccionCli(direccion);

            clienteService.guardar(cli);  // cascade actualiza Persona
            ra.addFlashAttribute("mensaje", "Cliente actualizado correctamente");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/clientes/editar/" + doc;
        }
        return "redirect:/admin/clientes";
    }

    // ===================== PERSONAS (vista general) =====================
    /**
     * Lista unificada de todas las personas del sistema, indicando si son
     * EMPLEADO, CLIENTE o ambos (cuando un mismo documento aparece en las dos
     * tablas).  Sirve como vista de auditoria rapida del modulo PERSONAS.
     */
    @GetMapping("/personas")
    public String personas(Model m) {
        List<Empleado> empleados = empleadoService.listarTodos();
        List<Cliente>  clientes  = clienteService.listarTodos();

        // Indexa documentos por tipo
        Set<String> docsEmp = empleados.stream()
                .map(Empleado::getDocumentoEmp).collect(Collectors.toSet());
        Set<String> docsCli = clientes.stream()
                .map(Cliente::getDocumentoCli).collect(Collectors.toSet());

        // Reune las personas evitando duplicados
        Map<String, Persona> porDoc = new HashMap<>();
        for (Empleado e : empleados) {
            if (e.getPersona() != null) porDoc.put(e.getPersona().getIdPersonaPerso(), e.getPersona());
        }
        for (Cliente c : clientes) {
            if (c.getPersona() != null) porDoc.put(c.getPersona().getIdPersonaPerso(), c.getPersona());
        }

        List<Map<String, Object>> filas = new ArrayList<>();
        for (Persona p : porDoc.values()) {
            Map<String, Object> fila = new HashMap<>();
            fila.put("persona", p);
            boolean esEmp = docsEmp.contains(p.getIdPersonaPerso());
            boolean esCli = docsCli.contains(p.getIdPersonaPerso());
            fila.put("esEmpleado", esEmp);
            fila.put("esCliente",  esCli);
            String tipo;
            if (esEmp && esCli)       tipo = "Empleado y Cliente";
            else if (esEmp)            tipo = "Empleado";
            else if (esCli)            tipo = "Cliente";
            else                       tipo = "Persona";
            fila.put("tipo", tipo);
            filas.add(fila);
        }
        filas.sort(Comparator.comparing(
                f -> ((Persona) f.get("persona")).getNombrePerso(),
                String.CASE_INSENSITIVE_ORDER));

        m.addAttribute("personas",      filas);
        m.addAttribute("totalEmpleados", empleados.size());
        m.addAttribute("totalClientes",  clientes.size());
        m.addAttribute("titulo", "Personas");
        return "admin/personas/lista";
    }

}
