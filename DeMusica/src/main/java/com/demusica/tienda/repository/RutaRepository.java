package com.demusica.tienda.repository;

import com.demusica.tienda.model.Ruta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repositorio JPA para la entidad Ruta */
@Repository
public interface RutaRepository extends JpaRepository<Ruta, Integer> {

    /** Hay otra ruta con la misma URL? */
    boolean existsByRutaRutIgnoreCaseAndIdRutasRutNot(String ruta, Integer excluirId);
}
