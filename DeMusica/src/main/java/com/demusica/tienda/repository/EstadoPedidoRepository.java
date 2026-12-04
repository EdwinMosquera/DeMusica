package com.demusica.tienda.repository;

import com.demusica.tienda.model.EstadoPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Repositorio JPA para la entidad EstadoPedido */
@Repository
public interface EstadoPedidoRepository extends JpaRepository<EstadoPedido, Integer> {
    Optional<EstadoPedido> findFirstByNombreEpdIgnoreCase(String nombre);

    /** Hay otro registro con el mismo nombre (sin distinguir mayusculas)? */
    boolean existsByNombreEpdIgnoreCaseAndIdEstadoEpdNot(String nombre, Integer excluirId);
}
