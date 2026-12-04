package com.demusica.tienda.dto.reporte;

import java.util.List;

/**
 * Resultado de cualquier reporte, ya formateado para mostrar.
 *
 * Al ser una estructura unica (columnas + filas + totales), la misma plantilla
 * HTML, el mismo PDF y el mismo CSV sirven para los seis reportes: no hay que
 * escribir una pantalla y un exportador por reporte.
 */
public record Reporte(
        String clave,
        String titulo,
        String subtitulo,
        List<Columna> columnas,
        List<List<Celda>> filas,
        /** Fila de totales (misma cantidad de celdas que las columnas) o null. */
        List<Celda> totales
) {

    /** Alineacion de la columna en la pantalla y en el PDF. */
    public enum Alineacion { IZQUIERDA, CENTRO, DERECHA }

    public record Columna(String titulo, Alineacion alineacion) {

        public static Columna texto(String titulo) {
            return new Columna(titulo, Alineacion.IZQUIERDA);
        }

        public static Columna numero(String titulo) {
            return new Columna(titulo, Alineacion.DERECHA);
        }

        public static Columna centrada(String titulo) {
            return new Columna(titulo, Alineacion.CENTRO);
        }
    }

    /**
     * Una celda guarda el texto que se muestra ("$1.250.000") y, cuando es un
     * numero, su valor crudo ("1250000"). Asi el PDF y la pantalla salen
     * formateados y el CSV sale con numeros que Excel sí puede sumar.
     */
    public record Celda(String texto, String crudo) {

        public static Celda de(String texto) {
            return new Celda(texto == null ? "" : texto, null);
        }

        public static Celda numero(String texto, String crudo) {
            return new Celda(texto, crudo);
        }

        /** Lo que se escribe en el CSV. */
        public String paraCsv() {
            return crudo != null ? crudo : texto;
        }
    }

    public boolean vacio() {
        return filas == null || filas.isEmpty();
    }
}
