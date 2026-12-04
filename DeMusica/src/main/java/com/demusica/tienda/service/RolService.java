package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.Rol;
import com.demusica.tienda.repository.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Rol — lógica de negocio */
@Service
public class RolService {

    @Autowired
    private RolRepository rolRepository;

    /** Listar todos los registros */
    public List<Rol> listarTodos() {
        return rolRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Rol> buscarPorId(Integer id) {
        return rolRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public Rol guardar(Rol entidad) {
        if (entidad.getNombreRol() != null) {
            entidad.setNombreRol(entidad.getNombreRol().trim());
        }
        Integer excluir = entidad.getIdRol() != null ? entidad.getIdRol() : -1;
        if (entidad.getNombreRol() != null
                && rolRepository.existsByNombreRolIgnoreCaseAndIdRolNot(entidad.getNombreRol(), excluir)) {
            throw new DuplicadoException("Ya existe un rol con el nombre '" + entidad.getNombreRol() + "'");
        }
        return rolRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        rolRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return rolRepository.existsById(id);
    }

}
