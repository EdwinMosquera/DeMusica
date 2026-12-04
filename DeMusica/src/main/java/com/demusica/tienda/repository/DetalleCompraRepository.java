package com.demusica.tienda.repository;

import com.demusica.tienda.model.DetalleCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repositorio JPA para la entidad DetalleCompra */
@Repository
public interface DetalleCompraRepository extends JpaRepository<DetalleCompra, Integer> {
}
