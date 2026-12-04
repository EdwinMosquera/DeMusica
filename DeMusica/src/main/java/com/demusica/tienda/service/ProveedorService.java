package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.Proveedor;
import com.demusica.tienda.repository.ProveedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Proveedor — lógica de negocio */
@Service
public class ProveedorService {

    @Autowired
    private ProveedorRepository proveedorRepository;

    /** Listar todos los registros */
    public List<Proveedor> listarTodos() {
        return proveedorRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Proveedor> buscarPorId(String id) {
        return proveedorRepository.findById(id);
    }

    /**
     * Registrar un proveedor NUEVO. Si el NIT ya existe se rechaza, para que
     * un registro nuevo no sobreescriba al proveedor que ya estaba guardado.
     */
    public Proveedor crear(Proveedor entidad) {
        String nit = entidad.getNitProv() == null ? "" : entidad.getNitProv().trim();
        if (nit.isEmpty()) {
            throw new IllegalArgumentException("El NIT del proveedor es obligatorio");
        }
        entidad.setNitProv(nit);

        if (proveedorRepository.existsById(nit)) {
            throw new DuplicadoException(
                    "El NIT " + nit + " ya esta registrado para otro proveedor");
        }
        return proveedorRepository.save(entidad);
    }

    /** Guardar o actualizar un registro */
    public Proveedor guardar(Proveedor entidad) {
        return proveedorRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(String id) {
        proveedorRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(String id) {
        return proveedorRepository.existsById(id);
    }
}
