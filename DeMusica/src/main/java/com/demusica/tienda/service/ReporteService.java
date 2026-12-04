package com.demusica.tienda.service;

import com.demusica.tienda.dto.reporte.FiltroReporte;
import com.demusica.tienda.dto.reporte.Reporte;
import com.demusica.tienda.dto.reporte.Reporte.Celda;
import com.demusica.tienda.dto.reporte.Reporte.Columna;
import com.demusica.tienda.repository.ReporteRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Armado de los seis reportes del panel. Cada metodo convierte el resultado de
 * la consulta en un {@link Reporte} (columnas, filas y totales ya formateados),
 * que es lo que consumen la pantalla, el PDF y el CSV.
 */
@Service
public class ReporteService {

    /** Reportes disponibles: clave de la URL -> nombre que se muestra. */
    public static final Map<String, String> DISPONIBLES = new LinkedHashMap<>();
    static {
        DISPONIBLES.put("ventas-periodo",    "Ventas por periodo");
        DISPONIBLES.put("mas-vendidos",      "Productos mas vendidos");
        DISPONIBLES.put("ventas-agrupadas",  "Ventas por categoria, marca o modelo");
        DISPONIBLES.put("stock-valorizado",  "Stock actual valorizado");
        DISPONIBLES.put("bajo-minimo",       "Productos bajo minimo");
        DISPONIBLES.put("compras-proveedor", "Compras por proveedor");
    }

    private static final DateTimeFormatter F_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ReporteRepository reporteRepository;

    public ReporteService(ReporteRepository reporteRepository) {
        this.reporteRepository = reporteRepository;
    }

    public boolean existe(String clave) {
        return DISPONIBLES.containsKey(clave);
    }

    public String nombre(String clave) {
        return DISPONIBLES.get(clave);
    }

    /** Punto de entrada unico: arma el reporte que pide la clave. */
    public Reporte generar(String clave, FiltroReporte filtroCrudo) {
        if (!existe(clave)) {
            throw new IllegalArgumentException("Reporte no valido: " + clave);
        }
        FiltroReporte f = filtroCrudo.conDefectos(clave);

        return switch (clave) {
            case "ventas-periodo"    -> ventasPorPeriodo(f);
            case "mas-vendidos"      -> productosMasVendidos(f);
            case "ventas-agrupadas"  -> ventasAgrupadas(f);
            case "stock-valorizado"  -> stockValorizado();
            case "bajo-minimo"       -> bajoMinimo(f);
            case "compras-proveedor" -> comprasPorProveedor(f);
            default -> throw new IllegalArgumentException("Reporte no valido: " + clave);
        };
    }

    /* ===================== 1. Ventas por periodo ===================== */

    private Reporte ventasPorPeriodo(FiltroReporte f) {
        String formato = switch (f.agrupar()) {
            case "DIA"  -> "%Y-%m-%d";
            case "ANIO" -> "%Y";
            default     -> "%Y-%m";
        };
        var datos = reporteRepository.ventasPorPeriodo(f.desde(), f.hasta(), formato);

        List<List<Celda>> filas = new ArrayList<>();
        long facturas = 0;
        BigDecimal subtotal = BigDecimal.ZERO, impuesto = BigDecimal.ZERO, total = BigDecimal.ZERO;

        for (Map<String, Object> d : datos) {
            facturas += entero(d.get("facturas"));
            subtotal  = subtotal.add(monto(d.get("subtotal")));
            impuesto  = impuesto.add(monto(d.get("impuesto")));
            total     = total.add(monto(d.get("total")));

            filas.add(List.of(
                    Celda.de(texto(d.get("periodo"))),
                    numero(entero(d.get("facturas"))),
                    dinero(monto(d.get("subtotal"))),
                    dinero(monto(d.get("impuesto"))),
                    dinero(monto(d.get("total")))
            ));
        }

        return new Reporte(
                "ventas-periodo",
                "Ventas por periodo",
                "Del %s al %s, agrupado por %s. No incluye pedidos cancelados."
                        .formatted(f.desde().format(F_FECHA), f.hasta().format(F_FECHA),
                                   f.agrupar().toLowerCase()),
                List.of(Columna.texto("Periodo"), Columna.numero("Facturas"),
                        Columna.numero("Subtotal"), Columna.numero("IVA"), Columna.numero("Total")),
                filas,
                List.of(Celda.de("TOTAL"), numero(facturas),
                        dinero(subtotal), dinero(impuesto), dinero(total))
        );
    }

    /* ===================== 2. Productos mas vendidos ===================== */

    private Reporte productosMasVendidos(FiltroReporte f) {
        var datos = reporteRepository.productosMasVendidos(f.desde(), f.hasta(), f.limite());

        List<List<Celda>> filas = new ArrayList<>();
        long unidades = 0;
        BigDecimal total = BigDecimal.ZERO;

        for (Map<String, Object> d : datos) {
            unidades += entero(d.get("unidades"));
            total     = total.add(monto(d.get("total")));

            filas.add(List.of(
                    Celda.de(texto(d.get("id"))),
                    Celda.de(texto(d.get("producto"))),
                    Celda.de(texto(d.get("categoria"))),
                    Celda.de(texto(d.get("marca"))),
                    numero(entero(d.get("unidades"))),
                    dinero(monto(d.get("total")))
            ));
        }

        return new Reporte(
                "mas-vendidos",
                "Productos mas vendidos",
                "Del %s al %s. Top %d por unidades vendidas. No incluye pedidos cancelados."
                        .formatted(f.desde().format(F_FECHA), f.hasta().format(F_FECHA), f.limite()),
                List.of(Columna.centrada("ID"), Columna.texto("Producto"),
                        Columna.texto("Categoria"), Columna.texto("Marca"),
                        Columna.numero("Unidades"), Columna.numero("Total vendido")),
                filas,
                List.of(Celda.de("TOTAL"), Celda.de(""), Celda.de(""), Celda.de(""),
                        numero(unidades), dinero(total))
        );
    }

    /* ============ 3. Ventas por categoria / marca / modelo ============ */

    private Reporte ventasAgrupadas(FiltroReporte f) {
        String agrupar = switch (f.agrupar()) {
            case "MARCA", "MODELO" -> f.agrupar();
            default -> "CATEGORIA";
        };
        var datos = reporteRepository.ventasAgrupadas(f.desde(), f.hasta(), agrupar);

        // Para la columna de participacion sobre el total vendido
        BigDecimal granTotal = BigDecimal.ZERO;
        for (Map<String, Object> d : datos) {
            granTotal = granTotal.add(monto(d.get("total")));
        }

        List<List<Celda>> filas = new ArrayList<>();
        long productos = 0, unidades = 0;

        for (Map<String, Object> d : datos) {
            productos += entero(d.get("productos"));
            unidades  += entero(d.get("unidades"));
            BigDecimal t = monto(d.get("total"));

            filas.add(List.of(
                    Celda.de(texto(d.get("grupo"))),
                    numero(entero(d.get("productos"))),
                    numero(entero(d.get("pedidos"))),
                    numero(entero(d.get("unidades"))),
                    dinero(t),
                    porcentaje(t, granTotal)
            ));
        }

        String etiqueta = switch (agrupar) {
            case "MARCA"  -> "marca";
            case "MODELO" -> "modelo";
            default       -> "categoria";
        };

        return new Reporte(
                "ventas-agrupadas",
                "Ventas por " + etiqueta,
                "Del %s al %s. No incluye pedidos cancelados."
                        .formatted(f.desde().format(F_FECHA), f.hasta().format(F_FECHA)),
                List.of(Columna.texto(etiqueta.substring(0, 1).toUpperCase() + etiqueta.substring(1)),
                        Columna.numero("Productos"), Columna.numero("Pedidos"),
                        Columna.numero("Unidades"), Columna.numero("Total vendido"),
                        Columna.numero("Participacion")),
                filas,
                List.of(Celda.de("TOTAL"), numero(productos), Celda.de(""),
                        numero(unidades), dinero(granTotal),
                        Celda.numero(filas.isEmpty() ? "0,0%" : "100,0%",
                                     filas.isEmpty() ? "0,0" : "100,0"))
        );
    }

    /* ===================== 4. Stock actual valorizado ===================== */

    private Reporte stockValorizado() {
        var datos = reporteRepository.stockValorizado();

        List<List<Celda>> filas = new ArrayList<>();
        long stock = 0;
        BigDecimal valor = BigDecimal.ZERO;

        for (Map<String, Object> d : datos) {
            stock += entero(d.get("stock"));
            valor  = valor.add(monto(d.get("valor")));

            filas.add(List.of(
                    Celda.de(texto(d.get("id"))),
                    Celda.de(texto(d.get("producto"))),
                    Celda.de(texto(d.get("categoria"))),
                    Celda.de(texto(d.get("marca"))),
                    Celda.de(texto(d.get("estado"))),
                    numero(entero(d.get("stock"))),
                    dinero(monto(d.get("costo"))),
                    dinero(monto(d.get("valor")))
            ));
        }

        return new Reporte(
                "stock-valorizado",
                "Stock actual valorizado",
                "Al %s. Solo cuenta el inventario activo; el valor usa el ultimo precio de costo registrado."
                        .formatted(LocalDate.now().format(F_FECHA)),
                List.of(Columna.centrada("ID"), Columna.texto("Producto"),
                        Columna.texto("Categoria"), Columna.texto("Marca"),
                        Columna.texto("Estado"), Columna.numero("Stock"),
                        Columna.numero("Costo unitario"), Columna.numero("Valor en inventario")),
                filas,
                List.of(Celda.de("TOTAL"), Celda.de(""), Celda.de(""), Celda.de(""), Celda.de(""),
                        numero(stock), Celda.de(""), dinero(valor))
        );
    }

    /* ===================== 5. Productos bajo minimo ===================== */

    private Reporte bajoMinimo(FiltroReporte f) {
        var datos = reporteRepository.bajoMinimo(f.minimo());

        List<List<Celda>> filas = new ArrayList<>();
        long stock = 0, vendidas = 0;

        for (Map<String, Object> d : datos) {
            stock    += entero(d.get("stock"));
            vendidas += entero(d.get("vendidas90"));

            filas.add(List.of(
                    Celda.de(texto(d.get("id"))),
                    Celda.de(texto(d.get("producto"))),
                    Celda.de(texto(d.get("categoria"))),
                    Celda.de(texto(d.get("marca"))),
                    Celda.de(texto(d.get("estado"))),
                    numero(entero(d.get("stock"))),
                    numero(entero(d.get("vendidas90"))),
                    dinero(monto(d.get("costo")))
            ));
        }

        return new Reporte(
                "bajo-minimo",
                "Productos bajo minimo",
                "Productos con %d unidades o menos, al %s. 'Vendidas 90 dias' ayuda a priorizar la reposicion."
                        .formatted(f.minimo(), LocalDate.now().format(F_FECHA)),
                List.of(Columna.centrada("ID"), Columna.texto("Producto"),
                        Columna.texto("Categoria"), Columna.texto("Marca"),
                        Columna.texto("Estado"), Columna.numero("Stock"),
                        Columna.numero("Vendidas 90 dias"), Columna.numero("Costo unitario")),
                filas,
                List.of(Celda.de("TOTAL (" + filas.size() + " productos)"),
                        Celda.de(""), Celda.de(""), Celda.de(""), Celda.de(""),
                        numero(stock), numero(vendidas), Celda.de(""))
        );
    }

    /* ===================== 6. Compras por proveedor ===================== */

    private Reporte comprasPorProveedor(FiltroReporte f) {
        var datos = reporteRepository.comprasPorProveedor(f.desde(), f.hasta());

        List<List<Celda>> filas = new ArrayList<>();
        long compras = 0, unidades = 0;
        BigDecimal total = BigDecimal.ZERO;

        for (Map<String, Object> d : datos) {
            compras  += entero(d.get("compras"));
            unidades += entero(d.get("unidades"));
            total     = total.add(monto(d.get("total")));

            filas.add(List.of(
                    Celda.de(texto(d.get("nit"))),
                    Celda.de(texto(d.get("proveedor"))),
                    numero(entero(d.get("compras"))),
                    numero(entero(d.get("unidades"))),
                    dinero(monto(d.get("total"))),
                    Celda.de(fecha(d.get("ultima")))
            ));
        }

        return new Reporte(
                "compras-proveedor",
                "Compras por proveedor",
                "Del %s al %s. No incluye compras canceladas."
                        .formatted(f.desde().format(F_FECHA), f.hasta().format(F_FECHA)),
                List.of(Columna.texto("NIT"), Columna.texto("Proveedor"),
                        Columna.numero("Compras"), Columna.numero("Unidades"),
                        Columna.numero("Total comprado"), Columna.centrada("Ultima compra")),
                filas,
                List.of(Celda.de("TOTAL"), Celda.de(""), numero(compras),
                        numero(unidades), dinero(total), Celda.de(""))
        );
    }

    /* ===================== formato y conversiones ===================== */

    /** $1.250.000  (igual que el resto del panel: punto de miles, sin decimales) */
    private Celda dinero(BigDecimal valor) {
        BigDecimal v = valor == null ? BigDecimal.ZERO : valor;
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,##0", s);
        return Celda.numero("$" + df.format(v), v.setScale(0, java.math.RoundingMode.HALF_UP).toPlainString());
    }

    private Celda numero(long valor) {
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,##0", s);
        return Celda.numero(df.format(valor), String.valueOf(valor));
    }

    private Celda porcentaje(BigDecimal parte, BigDecimal total) {
        if (total == null || total.signum() == 0) {
            return Celda.numero("0,0%", "0");
        }
        BigDecimal pct = parte.multiply(BigDecimal.valueOf(100))
                .divide(total, 1, java.math.RoundingMode.HALF_UP);
        String conComa = pct.toPlainString().replace('.', ',');
        // El CSV lleva la coma decimal para que Excel en espanol lo tome como numero
        return Celda.numero(conComa + "%", conComa);
    }

    private String texto(Object o) {
        return o == null ? "-" : String.valueOf(o);
    }

    private String fecha(Object o) {
        if (o == null) {
            return "-";
        }
        if (o instanceof java.sql.Date d) {
            return d.toLocalDate().format(F_FECHA);
        }
        if (o instanceof LocalDate d) {
            return d.format(F_FECHA);
        }
        return String.valueOf(o);
    }

    private long entero(Object o) {
        if (o == null) {
            return 0L;
        }
        if (o instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(o).trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private BigDecimal monto(Object o) {
        if (o == null) {
            return BigDecimal.ZERO;
        }
        if (o instanceof BigDecimal b) {
            return b;
        }
        if (o instanceof Number n) {
            return BigDecimal.valueOf(n.doubleValue());
        }
        try {
            return new BigDecimal(String.valueOf(o).trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
