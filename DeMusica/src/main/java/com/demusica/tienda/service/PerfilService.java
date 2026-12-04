package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.Perfil;
import com.demusica.tienda.repository.PerfilRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Perfil — lógica de negocio */
@Service
public class PerfilService {

    @Autowired
    private PerfilRepository perfilRepository;

    /** Listar todos los registros */
    public List<Perfil> listarTodos() {
        return perfilRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Perfil> buscarPorId(Integer id) {
        return perfilRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public Perfil guardar(Perfil entidad) {
        if (entidad.getNombrePer() != null) {
            entidad.setNombrePer(entidad.getNombrePer().trim());
        }
        if (entidad.getNombrePer() != null && entidad.getRol() != null) {
            Integer excluir = entidad.getIdPerfilPer() != null ? entidad.getIdPerfilPer() : -1;
            if (perfilRepository.existsByNombrePerIgnoreCaseAndRol_IdRolAndIdPerfilPerNot(
                    entidad.getNombrePer(), entidad.getRol().getIdRol(), excluir)) {
                throw new DuplicadoException("Ya existe un perfil '" + entidad.getNombrePer() + "' en ese rol");
            }
        }
        return perfilRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        perfilRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return perfilRepository.existsById(id);
    }
}
