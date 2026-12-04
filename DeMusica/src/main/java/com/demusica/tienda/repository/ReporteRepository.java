package com.demusica.tienda.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Consultas de los reportes. Van en SQL nativo porque son agregaciones
 * (SUM, COUNT, GROUP BY) que no corresponden a ninguna entidad.
 *
 * Reglas de negocio aplicadas en todas las consultas de ventas:
 *   - Se excluyen los pedidos CANCELADOS: su stock se devolvio al inventario,
 *     asi que no son venta.
 *   - El valor de una linea es CANTIDAD * PRECIO_UNITARIO - DESCUENTO
 *     (el descuento se guarda como valor en pesos, igual que en
 *     DetallePedido.getSubtotal()).
 * En compras se excluyen las CANCELADAS por la misma razon.
 */
@Repository
public class ReporteRepository {

    private final JdbcTemplate jdbc;

    public ReporteRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Pedidos cancelados: se descartan de los reportes de ventas. */
    private static final String EXCLUIR_CANCELADOS = """
            AND UPPER(TRIM(ep.NOMBRE_EPD)) <> 'CANCELADO'
            """;

    private static final String VALOR_LINEA =
            "(dp.CANTIDAD_DETP * dp.PRECIO_UNITARIO_DETP - IFNULL(dp.DESCUENTO_DETP, 0))";

    /* ===================== 1. Ventas por periodo ===================== */

    /**
     * @param formato formato de MySQL para agrupar: '%Y-%m-%d', '%Y-%m' o '%Y'
     */
    public List<Map<String, Object>> ventasPorPeriodo(LocalDate desde, LocalDate hasta, String formato) {
        String sql = """
                SELECT DATE_FORMAT(f.FECHA_EMISION_FAC, ?)      AS periodo,
                       COUNT(*)                                 AS facturas,
                       IFNULL(SUM(f.SUBTOTAL_FAC), 0)           AS subtotal,
                       IFNULL(SUM(f.IMPUESTO_FAC), 0)           AS impuesto,
                       IFNULL(SUM(f.TOTAL_FAC), 0)              AS total
                  FROM facturas f
                 WHERE f.FECHA_EMISION_FAC BETWEEN ? AND ?
                   AND NOT EXISTS (
                        SELECT 1
                          FROM detalle_pedido dp
                          JOIN pedidos        p  ON p.ID_PEDIDO_PED  = dp.PEDIDOS_ID_PEDIDO_DETP
                          JOIN estados_pedido ep ON ep.ID_ESTADO_EPD = p.ESTADOS_ID_ESTADO_PED
                         WHERE dp.FACTURAS_NUMERO_FACTURA_DETP = f.NUMERO_FACTURA_FAC
                           AND UPPER(TRIM(ep.NOMBRE_EPD)) = 'CANCELADO')
                 GROUP BY periodo
                 ORDER BY periodo
                """;
        return jdbc.queryForList(sql, formato, desde, hasta);
    }

    /* ===================== 2. Productos mas vendidos ===================== */

    public List<Map<String, Object>> productosMasVendidos(LocalDate desde, LocalDate hasta, int limite) {
        String sql = """
                SELECT pr.ID_PRODUCTO_PRO                AS id,
                       pr.NOMBRE_PRO                     AS producto,
                       IFNULL(c.NOMBRE_CAT, '-')         AS categoria,
                       IFNULL(m.NOMBRE_MAR, '-')         AS marca,
                       SUM(dp.CANTIDAD_DETP)             AS unidades,
                       SUM(%s)                           AS total
                  FROM detalle_pedido  dp
                  JOIN pedidos         p  ON p.ID_PEDIDO_PED   = dp.PEDIDOS_ID_PEDIDO_DETP
                  JOIN estados_pedido  ep ON ep.ID_ESTADO_EPD  = p.ESTADOS_ID_ESTADO_PED
                  JOIN productos       pr ON pr.ID_PRODUCTO_PRO = dp.PRODUCTOS_ID_PRODUCTO_DETP
                  LEFT JOIN categorias c  ON c.ID_CATEGORIA_CAT = pr.ID_CATEGORIA_PRO
                  LEFT JOIN marca      m  ON m.ID_MARCA_MAR     = pr.MARCA_ID_MARCA_PRO
                 WHERE p.FECHA_PED BETWEEN ? AND ?
                       %s
                 GROUP BY pr.ID_PRODUCTO_PRO, pr.NOMBRE_PRO, c.NOMBRE_CAT, m.NOMBRE_MAR
                 ORDER BY unidades DESC, total DESC
                 LIMIT ?
                """.formatted(VALOR_LINEA, EXCLUIR_CANCELADOS);
        return jdbc.queryForList(sql, desde, hasta, limite);
    }

    /* ============ 3. Ventas por categoria / marca / modelo ============ */

    /**
     * @param agrupar CATEGORIA, MARCA o MODELO (ya validado por el servicio)
     */
    public List<Map<String, Object>> ventasAgrupadas(LocalDate desde, LocalDate hasta, String agrupar) {
        String grupo = switch (agrupar) {
            case "MARCA"  -> "IFNULL(m.NOMBRE_MAR, 'Sin marca')";
            case "MODELO" -> "IFNULL(mo.NOMBRE_MOD, 'Sin modelo')";
            default       -> "IFNULL(c.NOMBRE_CAT, 'Sin categoria')";
        };
        String sql = """
                SELECT %s                                     AS grupo,
                       COUNT(DISTINCT pr.ID_PRODUCTO_PRO)     AS productos,
                       COUNT(DISTINCT p.ID_PEDIDO_PED)        AS pedidos,
                       SUM(dp.CANTIDAD_DETP)                  AS unidades,
                       SUM(%s)                                AS total
                  FROM detalle_pedido  dp
                  JOIN pedidos         p  ON p.ID_PEDIDO_PED   = dp.PEDIDOS_ID_PEDIDO_DETP
                  JOIN estados_pedido  ep ON ep.ID_ESTADO_EPD  = p.ESTADOS_ID_ESTADO_PED
                  JOIN productos       pr ON pr.ID_PRODUCTO_PRO = dp.PRODUCTOS_ID_PRODUCTO_DETP
                  LEFT JOIN categorias c  ON c.ID_CATEGORIA_CAT = pr.ID_CATEGORIA_PRO
                  LEFT JOIN marca      m  ON m.ID_MARCA_MAR     = pr.MARCA_ID_MARCA_PRO
                  LEFT JOIN modelo     mo ON mo.ID_MODELO_MOD   = pr.MODELO_ID_MODELO_PRO
                 WHERE p.FECHA_PED BETWEEN ? AND ?
                       %s
                 GROUP BY grupo
                 ORDER BY total DESC, unidades DESC
                """.formatted(grupo, VALOR_LINEA, EXCLUIR_CANCELADOS);
        return jdbc.queryForList(sql, desde, hasta);
    }

    /* ===================== 4. Stock actual valorizado ===================== */

    /**
     * Todo el catalogo con su inventario ACTIVO. Los productos sin inventario
     * activo aparecen con stock 0, que es justo lo que hay que ver.
     */
    public List<Map<String, Object>> stockValorizado() {
        String sql = """
                SELECT pr.ID_PRODUCTO_PRO                     AS id,
                       pr.NOMBRE_PRO                          AS producto,
                       IFNULL(c.NOMBRE_CAT, '-')              AS categoria,
                       IFNULL(m.NOMBRE_MAR, '-')              AS marca,
                       IFNULL(epr.NOMBRE_EPR, '-')            AS estado,
                       IFNULL(i.STOCK_INV, 0)                 AS stock,
                       IFNULL(i.PRECIO_COSTO_INV, 0)          AS costo,
                       IFNULL(i.STOCK_INV, 0) * IFNULL(i.PRECIO_COSTO_INV, 0) AS valor
                  FROM productos pr
                  LEFT JOIN inventarios i ON i.PRODUCTOS_ID_PRODUCTO_INV = pr.ID_PRODUCTO_PRO
                                         AND i.ACTIVO_INV IN ('S', '1')
                  LEFT JOIN categorias  c   ON c.ID_CATEGORIA_CAT  = pr.ID_CATEGORIA_PRO
                  LEFT JOIN marca       m   ON m.ID_MARCA_MAR      = pr.MARCA_ID_MARCA_PRO
                  LEFT JOIN estados_producto epr ON epr.ID_ESTADO_EPR = pr.ESTADOS_PRODUCTO_ID_ESTADO_PRO
                 ORDER BY valor DESC, pr.NOMBRE_PRO
                """;
        return jdbc.queryForList(sql);
    }

    /* ===================== 5. Productos bajo minimo ===================== */

    public List<Map<String, Object>> bajoMinimo(int minimo) {
        String sql = """
                SELECT pr.ID_PRODUCTO_PRO                     AS id,
                       pr.NOMBRE_PRO                          AS producto,
                       IFNULL(c.NOMBRE_CAT, '-')              AS categoria,
                       IFNULL(m.NOMBRE_MAR, '-')              AS marca,
                       IFNULL(epr.NOMBRE_EPR, '-')            AS estado,
                       IFNULL(i.STOCK_INV, 0)                 AS stock,
                       (SELECT IFNULL(SUM(dp.CANTIDAD_DETP), 0)
                          FROM detalle_pedido dp
                          JOIN pedidos        p2 ON p2.ID_PEDIDO_PED  = dp.PEDIDOS_ID_PEDIDO_DETP
                          JOIN estados_pedido e2 ON e2.ID_ESTADO_EPD  = p2.ESTADOS_ID_ESTADO_PED
                         WHERE dp.PRODUCTOS_ID_PRODUCTO_DETP = pr.ID_PRODUCTO_PRO
                           AND UPPER(TRIM(e2.NOMBRE_EPD)) <> 'CANCELADO'
                           AND p2.FECHA_PED >= DATE_SUB(CURDATE(), INTERVAL 90 DAY)
                       )                                      AS vendidas90,
                       IFNULL(i.PRECIO_COSTO_INV, 0)          AS costo
                  FROM productos pr
                  LEFT JOIN inventarios i ON i.PRODUCTOS_ID_PRODUCTO_INV = pr.ID_PRODUCTO_PRO
                                         AND i.ACTIVO_INV IN ('S', '1')
                  LEFT JOIN categorias  c   ON c.ID_CATEGORIA_CAT  = pr.ID_CATEGORIA_PRO
                  LEFT JOIN marca       m   ON m.ID_MARCA_MAR      = pr.MARCA_ID_MARCA_PRO
                  LEFT JOIN estados_producto epr ON epr.ID_ESTADO_EPR = pr.ESTADOS_PRODUCTO_ID_ESTADO_PRO
                 WHERE IFNULL(i.STOCK_INV, 0) <= ?
                 ORDER BY stock, vendidas90 DESC, pr.NOMBRE_PRO
                """;
        return jdbc.queryForList(sql, minimo);
    }

    /* ===================== 6. Compras por proveedor ===================== */

    public List<Map<String, Object>> comprasPorProveedor(LocalDate desde, LocalDate hasta) {
        String sql = """
                SELECT pv.NIT_PROV                            AS nit,
                       pv.NOMBRE_PROV                         AS proveedor,
                       COUNT(*)                               AS compras,
                       IFNULL(SUM(co.TOTAL_COM), 0)           AS total,
                       MAX(co.FECHA_COMPRA_COM)               AS ultima,
                       (SELECT IFNULL(SUM(dc.CANTIDAD_DET), 0)
                          FROM detalle_compra dc
                          JOIN compras c2 ON c2.ID_COMPRA_COM = dc.COMPRAS_ID_COMPRA_DET
                          JOIN estados_compra e2 ON e2.ID_ESTADO_ECOM = c2.ESTADOS_COMPRA_COM
                         WHERE c2.PROVEEDORES_NIT_COM = pv.NIT_PROV
                           AND c2.FECHA_COMPRA_COM BETWEEN ? AND ?
                           AND UPPER(TRIM(e2.NOMBRE_ECOM)) <> 'CANCELADA'
                       )                                      AS unidades
                  FROM compras        co
                  JOIN proveedores    pv  ON pv.NIT_PROV        = co.PROVEEDORES_NIT_COM
                  JOIN estados_compra ec  ON ec.ID_ESTADO_ECOM  = co.ESTADOS_COMPRA_COM
                 WHERE co.FECHA_COMPRA_COM BETWEEN ? AND ?
                   AND UPPER(TRIM(ec.NOMBRE_ECOM)) <> 'CANCELADA'
                 GROUP BY pv.NIT_PROV, pv.NOMBRE_PROV
                 ORDER BY total DESC
                """;
        return jdbc.queryForList(sql, desde, hasta, desde, hasta);
    }
}
