package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.EstadoCompra;
import com.demusica.tienda.repository.EstadoCompraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad EstadoPedido — lógica de negocio */
@Service
public class EstadoCompraService {

    @Autowired
    private EstadoCompraRepository estadoCompraRepository;

    /** Listar todos los registros */
    public List<EstadoCompra> listarTodos() {
        return estadoCompraRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<EstadoCompra> buscarPorId(Integer id) {
        return estadoCompraRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public EstadoCompra guardar(EstadoCompra entidad) {
        if (entidad.getNombreEcom() != null) {
            entidad.setNombreEcom(entidad.getNombreEcom().trim());
        }
        Integer excluir = entidad.getIdEstadoEcom() != null ? entidad.getIdEstadoEcom() : -1;
        if (entidad.getNombreEcom() != null
                && estadoCompraRepository.existsByNombreEcomIgnoreCaseAndIdEstadoEcomNot(entidad.getNombreEcom(), excluir)) {
            throw new DuplicadoException("Ya existe un estado de compra con el nombre '" + entidad.getNombreEcom() + "'");
        }
        return estadoCompraRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        estadoCompraRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return estadoCompraRepository.existsById(id);
    }
}
