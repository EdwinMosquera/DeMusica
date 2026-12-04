package com.demusica.tienda.repository;

import com.demusica.tienda.model.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repositorio JPA para la entidad Perfil */
@Repository
public interface PerfilRepository extends JpaRepository<Perfil, Integer> {

    /** Hay otro perfil con el mismo nombre dentro del mismo rol? */
    boolean existsByNombrePerIgnoreCaseAndRol_IdRolAndIdPerfilPerNot(
            String nombre, Integer idRol, Integer excluirId);
}
