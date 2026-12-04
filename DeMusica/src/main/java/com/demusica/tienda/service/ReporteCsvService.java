package com.demusica.tienda.service;

import com.demusica.tienda.dto.reporte.Reporte;
import com.demusica.tienda.dto.reporte.Reporte.Celda;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Exporta cualquier reporte a CSV para abrirlo en Excel.
 *
 * Detalles que hacen que Excel en espanol lo abra bien de una vez:
 *   - separador ';' (el que Excel espera con la configuracion regional de Colombia),
 *   - BOM UTF-8 al inicio, para que las tildes y las enes no salgan rotas,
 *   - los numeros van crudos (1250000), no formateados, para poder sumarlos.
 */
@Service
public class ReporteCsvService {

    private static final char SEPARADOR = ';';

    public byte[] generar(Reporte reporte) {
        StringBuilder sb = new StringBuilder();

        // Titulo y subtitulo como contexto del archivo
        sb.append(escapar(reporte.titulo())).append('\n');
        if (reporte.subtitulo() != null && !reporte.subtitulo().isBlank()) {
            sb.append(escapar(reporte.subtitulo())).append('\n');
        }
        sb.append('\n');

        // Encabezados
        for (int i = 0; i < reporte.columnas().size(); i++) {
            if (i > 0) {
                sb.append(SEPARADOR);
            }
            sb.append(escapar(reporte.columnas().get(i).titulo()));
        }
        sb.append('\n');

        // Filas
        if (!reporte.vacio()) {
            for (List<Celda> fila : reporte.filas()) {
                sb.append(linea(fila, reporte.columnas().size()));
            }
        }

        // Totales
        if (reporte.totales() != null && !reporte.totales().isEmpty()) {
            sb.append(linea(reporte.totales(), reporte.columnas().size()));
        }

        // BOM + contenido
        byte[] cuerpo = sb.toString().getBytes(StandardCharsets.UTF_8);
        byte[] salida = new byte[cuerpo.length + 3];
        salida[0] = (byte) 0xEF;
        salida[1] = (byte) 0xBB;
        salida[2] = (byte) 0xBF;
        System.arraycopy(cuerpo, 0, salida, 3, cuerpo.length);
        return salida;
    }

    private String linea(List<Celda> celdas, int columnas) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < columnas; i++) {
            if (i > 0) {
                sb.append(SEPARADOR);
            }
            sb.append(escapar(i < celdas.size() ? celdas.get(i).paraCsv() : ""));
        }
        return sb.append('\n').toString();
    }

    /** Entre comillas si trae separador, comillas o salto de linea. */
    private String escapar(String valor) {
        String v = valor == null ? "" : valor;
        if (v.indexOf(SEPARADOR) >= 0 || v.indexOf('"') >= 0
                || v.indexOf('\n') >= 0 || v.indexOf('\r') >= 0) {
            return '"' + v.replace("\"", "\"\"") + '"';
        }
        return v;
    }
}
