package com.demusica.tienda.repository;

import com.demusica.tienda.model.EstadoProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repositorio JPA para la entidad EstadoProducto */
@Repository
public interface EstadoProductoRepository extends JpaRepository<EstadoProducto, Integer> {

    /** Hay otro registro con el mismo nombre (sin distinguir mayusculas)? */
    boolean existsByNombreEprIgnoreCaseAndIdEstadoEprNot(String nombre, Integer excluirId);
}
