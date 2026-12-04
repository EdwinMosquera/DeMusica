package com.demusica.tienda.service;

import com.demusica.tienda.model.Factura;
import com.demusica.tienda.repository.FacturaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Factura — lógica de negocio */
@Service
public class FacturaService {

    @Autowired
    private FacturaRepository facturaRepository;

    /** Listar todos los registros */
    public List<Factura> listarTodos() {
        return facturaRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Factura> buscarPorId(Integer id) {
        return facturaRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public Factura guardar(Factura entidad) {
        return facturaRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        facturaRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return facturaRepository.existsById(id);
    }
}
