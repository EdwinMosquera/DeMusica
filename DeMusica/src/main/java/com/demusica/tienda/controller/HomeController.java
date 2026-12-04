package com.demusica.tienda.controller;

import com.demusica.tienda.model.Categoria;
import com.demusica.tienda.model.Marca;
import com.demusica.tienda.model.Modelo;
import com.demusica.tienda.model.Producto;
import com.demusica.tienda.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/")
@CrossOrigin(origins = "*")
public class HomeController {

    @Autowired
    private ProductoService productoService;
    @Autowired
    private CategoriaService categoriaService;
    @Autowired
    private InventarioService inventarioService;
    @Autowired
    private MarcaService marcaService;
    @Autowired
    private ModeloService modeloService;
    @Autowired
    private ClienteService clienteService;
    @Autowired
    private PedidoService pedidoService;


    @GetMapping({"", "/", "/index"})
    public String index(
            @RequestParam(required = false) Integer categoria,
            Model m) {

        // Todas las categorias (para renderizar las pestañas)
        m.addAttribute("categorias", categoriaService.listarTodos());

        // Productos: todos, o filtrados por categoria
        if (categoria != null) {
            m.addAttribute("productos", productoService.listarPorCategoria(categoria));
            m.addAttribute("categoriaActiva", categoria);
        } else {
            m.addAttribute("productos", productoService.listarTodos());
            m.addAttribute("categoriaActiva", null);
        }

        // Motivo por el que un producto no se puede agregar al carrito
        // (agotado, descontinuado o sin stock). Si se puede, no aparece en el mapa.
        @SuppressWarnings("unchecked")
        List<Producto> listados = (List<Producto>) m.getAttribute("productos");
        m.addAttribute("motivos", motivosNoDisponible(listados));

        m.addAttribute("titulo", "Catalogo");
        return "index";
    }

    /** idProducto -> motivo por el que no se puede vender (solo los no disponibles). */
    private Map<Integer, String> motivosNoDisponible(List<Producto> productos) {
        Map<Integer, String> motivos = new LinkedHashMap<>();
        if (productos == null) {
            return motivos;
        }
        for (Producto p : productos) {
            int stock = inventarioService.stockDisponible(p.getIdProductoPro());
            String motivo = ProductoService.motivoNoDisponible(p, stock);
            if (motivo != null) {
                motivos.put(p.getIdProductoPro(), motivo);
            }
        }
        return motivos;
    }

    /*
    @GetMapping("/buscar")
    public String buscar(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("productos", productoService.buscar(q));
        model.addAttribute("categorias", catalogoService.listarCategorias());
        model.addAttribute("termino", q);
        model.addAttribute("titulo", "Resultados: " + (q == null ? "" : q));
        return "index";
    }
    */


    @GetMapping("/productos/detalle/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        Optional<Producto> optionalProducto = productoService.buscarPorId(id);

        if (optionalProducto.isEmpty()) {
            return "redirect:/";
        }

        Producto p = optionalProducto.get();
        model.addAttribute("producto", p);
        int stock = inventarioService.stockDisponible(id);
        model.addAttribute("stock", stock);
        model.addAttribute("motivo", ProductoService.motivoNoDisponible(p, stock));
        model.addAttribute("titulo", p.getNombrePro());
        return "detalle";
    }

    @GetMapping("/mis-pedidos")
    public String misPedidos(@AuthenticationPrincipal UserDetails user, Model m) {
        var cliente = clienteService.porCorreo(user.getUsername()).orElseThrow();
        m.addAttribute("pedidos", pedidoService.listarDeCliente(cliente.getDocumentoCli()));
        m.addAttribute("titulo", "Mis pedidos");
        return "mis-pedidos";
    }

}
