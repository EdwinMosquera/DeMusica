package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.EstadoProducto;
import com.demusica.tienda.repository.EstadoProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad EstadoProducto — lógica de negocio */
@Service
public class EstadoProductoService {

    @Autowired
    private EstadoProductoRepository estadoProductoRepository;

    /** Listar todos los registros */
    public List<EstadoProducto> listarTodos() {
        return estadoProductoRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<EstadoProducto> buscarPorId(Integer id) {
        return estadoProductoRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public EstadoProducto guardar(EstadoProducto entidad) {
        if (entidad.getNombreEpr() != null) {
            entidad.setNombreEpr(entidad.getNombreEpr().trim());
        }
        Integer excluir = entidad.getIdEstadoEpr() != null ? entidad.getIdEstadoEpr() : -1;
        if (entidad.getNombreEpr() != null
                && estadoProductoRepository.existsByNombreEprIgnoreCaseAndIdEstadoEprNot(entidad.getNombreEpr(), excluir)) {
            throw new DuplicadoException("Ya existe un estado de producto con el nombre '" + entidad.getNombreEpr() + "'");
        }
        return estadoProductoRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        estadoProductoRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return estadoProductoRepository.existsById(id);
    }
}
