package com.demusica.tienda.repository;

import com.demusica.tienda.model.Marca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repositorio JPA para la entidad Marca */
@Repository
public interface MarcaRepository extends JpaRepository<Marca, Integer> {

    /** Hay otro registro con el mismo nombre (sin distinguir mayusculas)? */
    boolean existsByNombreMarIgnoreCaseAndIdMarcaMarNot(String nombre, Integer excluirId);
}
