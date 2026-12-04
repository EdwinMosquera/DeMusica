package com.demusica.tienda.repository;

import com.demusica.tienda.model.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repositorio JPA para la entidad Factura */
@Repository
public interface FacturaRepository extends JpaRepository<Factura, Integer> {
}
