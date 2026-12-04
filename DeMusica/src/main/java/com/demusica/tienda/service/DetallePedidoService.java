package com.demusica.tienda.service;

import com.demusica.tienda.model.DetallePedido;
import com.demusica.tienda.repository.DetallePedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad DetallePedido — lógica de negocio */
@Service
public class DetallePedidoService {

    @Autowired
    private DetallePedidoRepository detallePedidoRepository;

    /** Listar todos los registros */
    public List<DetallePedido> listarTodos() {
        return detallePedidoRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<DetallePedido> buscarPorId(Integer id) {
        return detallePedidoRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public DetallePedido guardar(DetallePedido entidad) {
        return detallePedidoRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        detallePedidoRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return detallePedidoRepository.existsById(id);
    }
}
