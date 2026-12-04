package com.demusica.tienda.controller;

import com.demusica.tienda.model.Rol;
import com.demusica.tienda.service.RolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Controlador REST para la entidad Rol */
@RestController
@RequestMapping("/api/roles")
@CrossOrigin(origins = "*")
public class RolController {

    @Autowired
    private RolService rolService;

    /** GET — Listar todos */
    @GetMapping
    public List<Rol> listarTodos() {
        return rolService.listarTodos();
    }

    /** GET — Buscar por ID */
    @GetMapping("/{id}")
    public ResponseEntity<Rol> buscarPorId(@PathVariable Integer id) {
        return rolService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** POST — Crear nuevo */
    @PostMapping
    public Rol crear(@RequestBody Rol entidad) {
        return rolService.guardar(entidad);
    }

    /** PUT — Actualizar existente */
    @PutMapping("/{id}")
    public ResponseEntity<Rol> actualizar(@PathVariable Integer id, @RequestBody Rol entidad) {
        if (!rolService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rolService.guardar(entidad));
    }

    /** DELETE — Eliminar por ID */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!rolService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        rolService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
