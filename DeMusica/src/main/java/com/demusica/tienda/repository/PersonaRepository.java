package com.demusica.tienda.repository;

import com.demusica.tienda.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Repositorio JPA para la entidad Persona */
@Repository
public interface PersonaRepository extends JpaRepository<Persona, String> {
    Optional<Persona> findByCorreoPerso(String correo);
    boolean existsByCorreoPerso(String correo);
}
