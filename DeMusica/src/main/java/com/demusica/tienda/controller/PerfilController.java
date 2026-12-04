package com.demusica.tienda.controller;

import com.demusica.tienda.model.Perfil;
import com.demusica.tienda.service.PerfilService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Controlador REST para la entidad Perfil */
@RestController
@RequestMapping("/api/perfiles")
@CrossOrigin(origins = "*")
public class PerfilController {

    @Autowired
    private PerfilService perfilService;

    /** GET — Listar todos */
    @GetMapping
    public List<Perfil> listarTodos() {
        return perfilService.listarTodos();
    }

    /** GET — Buscar por ID */
    @GetMapping("/{id}")
    public ResponseEntity<Perfil> buscarPorId(@PathVariable Integer id) {
        return perfilService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** POST — Crear nuevo */
    @PostMapping
    public Perfil crear(@RequestBody Perfil entidad) {
        return perfilService.guardar(entidad);
    }

    /** PUT — Actualizar existente */
    @PutMapping("/{id}")
    public ResponseEntity<Perfil> actualizar(@PathVariable Integer id, @RequestBody Perfil entidad) {
        if (!perfilService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(perfilService.guardar(entidad));
    }

    /** DELETE — Eliminar por ID */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!perfilService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        perfilService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
