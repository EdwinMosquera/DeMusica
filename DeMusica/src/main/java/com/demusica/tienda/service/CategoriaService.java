package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.Categoria;
import com.demusica.tienda.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Categoria — lógica de negocio */
@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    /** Listar todos los registros */
    public List<Categoria> listarTodos() {
        return categoriaRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Categoria> buscarPorId(Integer id) {
        return categoriaRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public Categoria guardar(Categoria entidad) {
        if (entidad.getNombreCat() != null) {
            entidad.setNombreCat(entidad.getNombreCat().trim());
        }
        Integer excluir = entidad.getIdCategoriaCat() != null ? entidad.getIdCategoriaCat() : -1;
        if (entidad.getNombreCat() != null
                && categoriaRepository.existsByNombreCatIgnoreCaseAndIdCategoriaCatNot(entidad.getNombreCat(), excluir)) {
            throw new DuplicadoException("Ya existe una categoría con el nombre '" + entidad.getNombreCat() + "'");
        }
        return categoriaRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        categoriaRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return categoriaRepository.existsById(id);
    }
}
