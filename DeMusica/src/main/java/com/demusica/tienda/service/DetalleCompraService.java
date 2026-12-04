package com.demusica.tienda.service;

import com.demusica.tienda.model.DetalleCompra;
import com.demusica.tienda.repository.DetalleCompraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad DetalleCompra — lógica de negocio */
@Service
public class DetalleCompraService {

    @Autowired
    private DetalleCompraRepository detalleCompraRepository;

    /** Listar todos los registros */
    public List<DetalleCompra> listarTodos() {
        return detalleCompraRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<DetalleCompra> buscarPorId(Integer id) {
        return detalleCompraRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public DetalleCompra guardar(DetalleCompra entidad) {
        return detalleCompraRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        detalleCompraRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return detalleCompraRepository.existsById(id);
    }
}
