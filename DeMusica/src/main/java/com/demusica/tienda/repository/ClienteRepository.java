package com.demusica.tienda.repository;

import com.demusica.tienda.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Repositorio JPA para la entidad Cliente */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, String> {
    Optional<Cliente> findByPersona_CorreoPerso(String correo);

    /** Esa persona ya esta registrada como cliente con otro documento? */
    boolean existsByPersona_IdPersonaPersoAndDocumentoCliNot(String idPersona, String documento);
}
