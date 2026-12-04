package com.demusica.tienda.repository;

import com.demusica.tienda.model.Modelo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repositorio JPA para la entidad Modelo */
@Repository
public interface ModeloRepository extends JpaRepository<Modelo, Integer> {

    /** Hay otro registro con el mismo nombre (sin distinguir mayusculas)? */
    boolean existsByNombreModIgnoreCaseAndIdModeloModNot(String nombre, Integer excluirId);
}
