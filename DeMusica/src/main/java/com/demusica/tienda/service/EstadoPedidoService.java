package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.EstadoPedido;
import com.demusica.tienda.repository.EstadoPedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad EstadoPedido — lógica de negocio */
@Service
public class EstadoPedidoService {

    @Autowired
    private EstadoPedidoRepository estadoPedidoRepository;

    /** Listar todos los registros */
    public List<EstadoPedido> listarTodos() {
        return estadoPedidoRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<EstadoPedido> buscarPorId(Integer id) {
        return estadoPedidoRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public EstadoPedido guardar(EstadoPedido entidad) {
        if (entidad.getNombreEpd() != null) {
            entidad.setNombreEpd(entidad.getNombreEpd().trim());
        }
        Integer excluir = entidad.getIdEstadoEpd() != null ? entidad.getIdEstadoEpd() : -1;
        if (entidad.getNombreEpd() != null
                && estadoPedidoRepository.existsByNombreEpdIgnoreCaseAndIdEstadoEpdNot(entidad.getNombreEpd(), excluir)) {
            throw new DuplicadoException("Ya existe un estado de pedido con el nombre '" + entidad.getNombreEpd() + "'");
        }
        return estadoPedidoRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        estadoPedidoRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return estadoPedidoRepository.existsById(id);
    }
}
