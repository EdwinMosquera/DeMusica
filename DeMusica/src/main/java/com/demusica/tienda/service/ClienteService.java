package com.demusica.tienda.service;

import com.demusica.tienda.exception.DuplicadoException;
import com.demusica.tienda.model.Cliente;
import com.demusica.tienda.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Servicio para la entidad Cliente — lógica de negocio */
@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    /** Listar todos los registros */
    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Cliente> porCorreo(String correo) {
        return clienteRepository.findByPersona_CorreoPerso(correo);
    }

    /** Buscar por ID */
    public Optional<Cliente> buscarPorId(String id) {
        return clienteRepository.findById(id);
    }

    /** Guardar o actualizar un registro */
    public Cliente guardar(Cliente entidad) {
        if (entidad.getPersona() != null && entidad.getDocumentoCli() != null
                && clienteRepository.existsByPersona_IdPersonaPersoAndDocumentoCliNot(
                        entidad.getPersona().getIdPersonaPerso(), entidad.getDocumentoCli())) {
            throw new DuplicadoException("Esa persona ya está registrada como cliente");
        }
        return clienteRepository.save(entidad);
    }

    /** Eliminar por ID */
    public void eliminar(String id) {
        clienteRepository.deleteById(id);
    }

    /** Verificar si existe */
    public boolean existe(String id) {
        return clienteRepository.existsById(id);
    }
}
