package com.demusica.tienda.repository;

import com.demusica.tienda.model.EstadoCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repositorio JPA para la entidad EstadoCompra */
@Repository
public interface EstadoCompraRepository extends JpaRepository<EstadoCompra, Integer> {

    /** Hay otro registro con el mismo nombre (sin distinguir mayusculas)? */
    boolean existsByNombreEcomIgnoreCaseAndIdEstadoEcomNot(String nombre, Integer excluirId);
}
