package com.demusica.tienda.repository;

import com.demusica.tienda.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repositorio JPA para la entidad Categoria */
@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    /** Hay otro registro con el mismo nombre (sin distinguir mayusculas)? */
    boolean existsByNombreCatIgnoreCaseAndIdCategoriaCatNot(String nombre, Integer excluirId);
}
