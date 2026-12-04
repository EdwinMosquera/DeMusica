package com.demusica.tienda.service;

import com.demusica.tienda.model.Persona;
import com.demusica.tienda.repository.PersonaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Persona — lógica de negocio */
@Service
public class PersonaService {

    @Autowired
    private PersonaRepository personaRepository;

    /** Listar todos los registros */
    public List<Persona> listarTodos() {
        return personaRepository.findAll();
    }

    /** Buscar por ID */
    public Optional<Persona> buscarPorId(String id) {
        return personaRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public Persona guardar(Persona entidad) {
        return personaRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(String id) {
        personaRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(String id) {
        return personaRepository.existsById(id);
    }

    public Optional<Persona> buscarPorCorreo(String correo) {
        return personaRepository.findByCorreoPerso(correo);
    }


}
