package com.demusica.tienda.repository;

import com.demusica.tienda.model.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Repositorio JPA para la entidad Inventario */
@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Integer> {

    /** Inventario activo del producto (suele ser un unico registro). */
    @Query("""
           SELECT i FROM Inventario i
           WHERE i.producto.idProductoPro = :idProducto
             AND i.activoInv = 'S'
           ORDER BY i.fechaActualizacionInv DESC
           """)
    Optional<Inventario> findActivoByProducto(@Param("idProducto") Integer idProducto);

    List<Inventario> findByActivoInvOrderByFechaActualizacionInvDesc(String activo);

    /** Inventario del producto sin filtrar por activoInv. */
    @Query("""
           SELECT i FROM Inventario i
           WHERE i.producto.idProductoPro = :idProducto
           ORDER BY i.fechaActualizacionInv DESC
           """)
    List<Inventario> findByProductoIdAny(@Param("idProducto") Integer idProducto);

    /**
     * Stock disponible del producto. Suma el stock de los registros de
     * inventario activos (acepta las convenciones 'S' y '1').
     * Reemplaza a la antigua funcion Oracle PKG_VENTAS.FN_STOCK_DISPONIBLE.
     */
    @Query(value = "SELECT fn_stock_disponible(:idProducto)", nativeQuery = true)
    Integer obtenerStockDisponible(@Param("idProducto") Integer idProducto);

    /** Ya existe otro registro ACTIVO ('S' o '1') de inventario para ese producto? */
    boolean existsByProducto_IdProductoProAndActivoInvInAndIdInventariosInvNot(
            Integer idProducto, List<String> activos, Integer excluirId);
}
