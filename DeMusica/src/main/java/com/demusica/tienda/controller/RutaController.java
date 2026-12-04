package com.demusica.tienda.controller;

import com.demusica.tienda.model.Ruta;
import com.demusica.tienda.service.RutaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Controlador REST para la entidad Ruta */
@RestController
@RequestMapping("/api/rutas")
@CrossOrigin(origins = "*")
public class RutaController {

    @Autowired
    private RutaService rutaService;

    /** GET — Listar todos */
    @GetMapping
    public List<Ruta> listarTodos() {
        return rutaService.listarTodos();
    }

    /** GET — Buscar por ID */
    @GetMapping("/{id}")
    public ResponseEntity<Ruta> buscarPorId(@PathVariable Integer id) {
        return rutaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** POST — Crear nuevo */
    @PostMapping
    public Ruta crear(@RequestBody Ruta entidad) {
        return rutaService.guardar(entidad);
    }

    /** PUT — Actualizar existente */
    @PutMapping("/{id}")
    public ResponseEntity<Ruta> actualizar(@PathVariable Integer id, @RequestBody Ruta entidad) {
        if (!rutaService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rutaService.guardar(entidad));
    }

    /** DELETE — Eliminar por ID */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!rutaService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        rutaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
