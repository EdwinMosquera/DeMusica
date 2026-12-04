package com.demusica.tienda.repository;

import com.demusica.tienda.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repositorio JPA para la entidad Proveedor */
@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, String> {
}
