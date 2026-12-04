package com.demusica.tienda.dto.reporte;

import java.time.LocalDate;

/**
 * Filtros que llegan de la pantalla del reporte. Los que no aplican al reporte
 * elegido simplemente se ignoran.
 *
 * @param desde    inicio del rango de fechas (inclusive)
 * @param hasta    fin del rango de fechas (inclusive)
 * @param agrupar  DIA | MES | ANIO  (ventas por periodo)
 *                 CATEGORIA | MARCA | MODELO  (ventas agrupadas)
 * @param limite   cuantas filas mostrar (productos mas vendidos)
 * @param minimo   stock minimo a partir del cual se considera que hay que reponer
 */
public record FiltroReporte(
        LocalDate desde,
        LocalDate hasta,
        String agrupar,
        Integer limite,
        Integer minimo
) {

    /** Rellena lo que venga vacio con valores por defecto sensatos. */
    public FiltroReporte conDefectos(String claveReporte) {
        LocalDate hoy = LocalDate.now();

        LocalDate d = desde;
        LocalDate h = hasta;
        if (h == null) {
            h = hoy;
        }
        if (d == null) {
            d = h.withDayOfMonth(1).minusMonths(5);   // ultimos 6 meses
        }
        if (d.isAfter(h)) {                            // fechas invertidas
            LocalDate tmp = d;
            d = h;
            h = tmp;
        }

        String a = (agrupar == null || agrupar.isBlank()) ? null : agrupar.trim().toUpperCase();
        if (a == null) {
            a = "ventas-agrupadas".equals(claveReporte) ? "CATEGORIA" : "MES";
        }

        int lim = (limite == null || limite < 1) ? 10 : Math.min(limite, 200);
        int min = (minimo == null || minimo < 0) ? 5 : minimo;

        return new FiltroReporte(d, h, a, lim, min);
    }
}
