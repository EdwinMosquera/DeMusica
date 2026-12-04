package com.demusica.tienda.controller;

import com.demusica.tienda.model.Acceso;
import com.demusica.tienda.service.AccesoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Controlador REST para la entidad Acceso */
@RestController
@RequestMapping("/api/accesos")
@CrossOrigin(origins = "*")
public class AccesoController {

    @Autowired
    private AccesoService accesoService;

    /** GET — Listar todos */
    @GetMapping
    public List<Acceso> listarTodos() {
        return accesoService.listarTodos();
    }

    /** GET — Buscar por ID */
    @GetMapping("/{id}")
    public ResponseEntity<Acceso> buscarPorId(@PathVariable Integer id) {
        return accesoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** POST — Crear nuevo */
    @PostMapping
    public Acceso crear(@RequestBody Acceso entidad) {
        return accesoService.guardar(entidad);
    }

    /** PUT — Actualizar existente */
    @PutMapping("/{id}")
    public ResponseEntity<Acceso> actualizar(@PathVariable Integer id, @RequestBody Acceso entidad) {
        if (!accesoService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(accesoService.guardar(entidad));
    }

    /** DELETE — Eliminar por ID */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!accesoService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        accesoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
