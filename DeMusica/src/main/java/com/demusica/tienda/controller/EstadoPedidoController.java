package com.demusica.tienda.controller;

import com.demusica.tienda.model.EstadoPedido;
import com.demusica.tienda.service.EstadoPedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Controlador REST para la entidad EstadoPedido */
@RestController
@RequestMapping("/api/estados-pedido")
@CrossOrigin(origins = "*")
public class EstadoPedidoController {

    @Autowired
    private EstadoPedidoService estadoPedidoService;

    /** GET — Listar todos */
    @GetMapping
    public List<EstadoPedido> listarTodos() {
        return estadoPedidoService.listarTodos();
    }

    /** GET — Buscar por ID */
    @GetMapping("/{id}")
    public ResponseEntity<EstadoPedido> buscarPorId(@PathVariable Integer id) {
        return estadoPedidoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** POST — Crear nuevo */
    @PostMapping
    public EstadoPedido crear(@RequestBody EstadoPedido entidad) {
        return estadoPedidoService.guardar(entidad);
    }

    /** PUT — Actualizar existente */
    @PutMapping("/{id}")
    public ResponseEntity<EstadoPedido> actualizar(@PathVariable Integer id, @RequestBody EstadoPedido entidad) {
        if (!estadoPedidoService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(estadoPedidoService.guardar(entidad));
    }

    /** DELETE — Eliminar por ID */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!estadoPedidoService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        estadoPedidoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
