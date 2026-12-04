package com.demusica.tienda.repository;

import com.demusica.tienda.model.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Repositorio JPA para la entidad Empleado */
@Repository
public interface EmpleadoRepository extends JpaRepository<Empleado, String> {
    Optional<Empleado> findByPersona_CorreoPerso(String correo);

    /** Esa persona ya esta registrada como empleado con otro documento? */
    boolean existsByPersona_IdPersonaPersoAndDocumentoEmpNot(String idPersona, String documento);
}
