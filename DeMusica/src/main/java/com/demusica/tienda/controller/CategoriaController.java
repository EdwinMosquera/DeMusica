package com.demusica.tienda.controller;

import com.demusica.tienda.model.Categoria;
import com.demusica.tienda.service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Controlador REST para la entidad Categoria */
@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "*")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    /** GET — Listar todos */
    @GetMapping
    public List<Categoria> listarTodos() {
        return categoriaService.listarTodos();
    }

    /** GET — Buscar por ID */
    @GetMapping("/{id}")
    public ResponseEntity<Categoria> buscarPorId(@PathVariable Integer id) {
        return categoriaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** POST — Crear nuevo */
    @PostMapping
    public Categoria crear(@RequestBody Categoria entidad) {
        return categoriaService.guardar(entidad);
    }

    /** PUT — Actualizar existente */
    @PutMapping("/{id}")
    public ResponseEntity<Categoria> actualizar(@PathVariable Integer id, @RequestBody Categoria entidad) {
        if (!categoriaService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(categoriaService.guardar(entidad));
    }

    /** DELETE — Eliminar por ID */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!categoriaService.existe(id)) {
            return ResponseEntity.notFound().build();
        }
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
