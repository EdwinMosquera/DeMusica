package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.Marca;
import com.demusica.tienda.repository.MarcaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Marca — lógica de negocio */
@Service
public class MarcaService {

    @Autowired
    private MarcaRepository marcaRepository;

    /** Listar todos los registros */
    public List<Marca> listarTodos() {
        return marcaRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Marca> buscarPorId(Integer id) {
        return marcaRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public Marca guardar(Marca entidad) {
        if (entidad.getNombreMar() != null) {
            entidad.setNombreMar(entidad.getNombreMar().trim());
        }
        Integer excluir = entidad.getIdMarcaMar() != null ? entidad.getIdMarcaMar() : -1;
        if (entidad.getNombreMar() != null
                && marcaRepository.existsByNombreMarIgnoreCaseAndIdMarcaMarNot(entidad.getNombreMar(), excluir)) {
            throw new DuplicadoException("Ya existe una marca con el nombre '" + entidad.getNombreMar() + "'");
        }
        return marcaRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        marcaRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return marcaRepository.existsById(id);
    }
}
