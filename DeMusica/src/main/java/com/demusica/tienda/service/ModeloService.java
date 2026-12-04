package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.Modelo;
import com.demusica.tienda.repository.ModeloRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Modelo — lógica de negocio */
@Service
public class ModeloService {

    @Autowired
    private ModeloRepository modeloRepository;

    /** Listar todos los registros */
    public List<Modelo> listarTodos() {
        return modeloRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Modelo> buscarPorId(Integer id) {
        return modeloRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public Modelo guardar(Modelo entidad) {
        if (entidad.getNombreMod() != null) {
            entidad.setNombreMod(entidad.getNombreMod().trim());
        }
        Integer excluir = entidad.getIdModeloMod() != null ? entidad.getIdModeloMod() : -1;
        if (entidad.getNombreMod() != null
                && modeloRepository.existsByNombreModIgnoreCaseAndIdModeloModNot(entidad.getNombreMod(), excluir)) {
            throw new DuplicadoException("Ya existe un modelo con el nombre '" + entidad.getNombreMod() + "'");
        }
        return modeloRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        modeloRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return modeloRepository.existsById(id);
    }
}
