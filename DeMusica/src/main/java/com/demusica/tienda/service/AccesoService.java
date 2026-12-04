package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.Acceso;
import com.demusica.tienda.repository.AccesoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Acceso — lógica de negocio */
@Service
public class AccesoService {

    @Autowired
    private AccesoRepository accesoRepository;

    /** Listar todos los registros */
    public List<Acceso> listarTodos() {
        return accesoRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Acceso> buscarPorId(Integer id) {
        return accesoRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public Acceso guardar(Acceso entidad) {
        if (entidad.getPerfil() != null && entidad.getRuta() != null) {
            Integer excluir = entidad.getIdAccesoAcc() != null ? entidad.getIdAccesoAcc() : -1;
            if (accesoRepository.existsByPerfil_IdPerfilPerAndRuta_IdRutasRutAndIdAccesoAccNot(
                    entidad.getPerfil().getIdPerfilPer(), entidad.getRuta().getIdRutasRut(), excluir)) {
                throw new DuplicadoException("Ese perfil ya tiene un acceso configurado para esa ruta");
            }
        }
        return accesoRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(Integer id) {
        accesoRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(Integer id) {
        return accesoRepository.existsById(id);
    }
}
