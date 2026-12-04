package com.demusica.tienda.repository;

import com.demusica.tienda.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repositorio JPA para la entidad Rol */
@Repository
public interface RolRepository extends JpaRepository<Rol, Integer> {

    /** Hay otro registro con el mismo nombre (sin distinguir mayusculas)? */
    boolean existsByNombreRolIgnoreCaseAndIdRolNot(String nombre, Integer excluirId);
}
