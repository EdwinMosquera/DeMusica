package com.demusica.tienda.repository;

import com.demusica.tienda.model.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repositorio JPA para la entidad Compra */
@Repository
public interface CompraRepository extends JpaRepository<Compra, Integer> {
}
