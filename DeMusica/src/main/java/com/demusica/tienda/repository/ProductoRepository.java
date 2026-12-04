package com.demusica.tienda.repository;

import com.demusica.tienda.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Repositorio JPA para la entidad Producto */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    /** Lista todos los productos cuyo estado se llama 'DISPONIBLE'. */
    List<Producto> findByEstadoProducto_NombreEprOrderByIdProductoProDesc(String nombreEpr);

    /** Productos por categoria (solo disponibles). */
    List<Producto> findByCategoria_IdCategoriaCatAndEstadoProducto_NombreEpr(Integer idCategoria, String estado);

    /** Busqueda por termino libre sobre nombre, marca o categoria. */
    @Query("""
           SELECT p FROM Producto p
           WHERE LOWER(p.nombrePro)        LIKE LOWER(CONCAT('%', :q, '%'))
              OR LOWER(p.marca.nombreMar)  LIKE LOWER(CONCAT('%', :q, '%'))
              OR LOWER(p.categoria.nombreCat) LIKE LOWER(CONCAT('%', :q, '%'))
           ORDER BY p.idProductoPro DESC
           """)
    List<Producto> buscarPorTermino(@Param("q") String termino);

    List<Producto> findByCategoria_IdCategoriaCat(Integer idCategoria);

    /** Existe otro producto con el mismo nombre, marca y modelo? */
    @Query("""
           SELECT COUNT(p) > 0 FROM Producto p
           WHERE UPPER(p.nombrePro) = UPPER(:nombre)
             AND p.marca.idMarcaMar = :idMarca
             AND p.modelo.idModeloMod = :idModelo
             AND p.idProductoPro <> :excluirId
           """)
    boolean existeDuplicado(@Param("nombre") String nombre,
                            @Param("idMarca") Integer idMarca,
                            @Param("idModelo") Integer idModelo,
                            @Param("excluirId") Integer excluirId);
}
