package com.demusica.tienda.service;

import com.demusica.tienda.dto.reporte.Reporte;
import com.demusica.tienda.dto.reporte.Reporte.Celda;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * PDF de cualquier reporte. Como todos los reportes comparten la estructura
 * {@link Reporte}, un solo generador sirve para los seis.
 * Usa los mismos colores y fuentes del PDF de factura.
 */
@Service
public class ReportePdfService {

    private static final Color GOLD  = new Color(212, 175, 55);
    private static final Color DARK  = new Color(40, 40, 40);
    private static final Color GRAY  = new Color(120, 120, 120);
    private static final Color LIGHT = new Color(245, 245, 245);

    private static final Font F_TITLE  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, GOLD);
    private static final Font F_SUB    = FontFactory.getFont(FontFactory.HELVETICA, 9, GRAY);
    private static final Font F_TH     = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.WHITE);
    private static final Font F_TD     = FontFactory.getFont(FontFactory.HELVETICA, 8, DARK);
    private static final Font F_TOTAL  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, DARK);
    private static final Font F_FOOTER = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 7, GRAY);

    private static final DateTimeFormatter F_GENERADO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] generar(Reporte reporte, String usuario) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            // Horizontal: los reportes tienen hasta 8 columnas
            Document doc = new Document(PageSize.LETTER.rotate(), 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Paragraph titulo = new Paragraph("DeMusica", F_TITLE);
            titulo.setSpacingAfter(2f);
            doc.add(titulo);

            Paragraph nombre = new Paragraph(reporte.titulo(),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, DARK));
            nombre.setSpacingAfter(2f);
            doc.add(nombre);

            if (reporte.subtitulo() != null && !reporte.subtitulo().isBlank()) {
                Paragraph sub = new Paragraph(reporte.subtitulo(), F_SUB);
                sub.setSpacingAfter(10f);
                doc.add(sub);
            }

            if (reporte.vacio()) {
                Paragraph vacio = new Paragraph(
                        "No hay datos para los filtros seleccionados.",
                        FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10, GRAY));
                vacio.setSpacingBefore(20f);
                doc.add(vacio);
            } else {
                doc.add(crearTabla(reporte));
            }

            Paragraph pie = new Paragraph(
                    "Generado el " + LocalDateTime.now().format(F_GENERADO)
                            + (usuario == null ? "" : " por " + usuario)
                            + "  -  DeMusica, control de inventarios y ventas",
                    F_FOOTER);
            pie.setSpacingBefore(14f);
            pie.setAlignment(Element.ALIGN_CENTER);
            doc.add(pie);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando el PDF del reporte", e);
        }
    }

    private PdfPTable crearTabla(Reporte reporte) {
        int columnas = reporte.columnas().size();
        PdfPTable tabla = new PdfPTable(columnas);
        tabla.setWidthPercentage(100);
        tabla.setHeaderRows(1);

        // Encabezado
        for (Reporte.Columna c : reporte.columnas()) {
            PdfPCell cel = new PdfPCell(new Phrase(c.titulo(), F_TH));
            cel.setBackgroundColor(DARK);
            cel.setPadding(5f);
            cel.setBorderWidth(0);
            cel.setHorizontalAlignment(alinear(c.alineacion()));
            tabla.addCell(cel);
        }

        // Filas (fondo alterno para que se lea mejor)
        boolean clara = false;
        for (List<Celda> fila : reporte.filas()) {
            for (int i = 0; i < columnas; i++) {
                String txt = i < fila.size() ? fila.get(i).texto() : "";
                PdfPCell cel = new PdfPCell(new Phrase(txt, F_TD));
                cel.setPadding(4f);
                cel.setBorderWidth(0);
                cel.setBorderWidthBottom(0.5f);
                cel.setBorderColorBottom(new Color(225, 225, 225));
                if (clara) {
                    cel.setBackgroundColor(LIGHT);
                }
                cel.setHorizontalAlignment(alinear(reporte.columnas().get(i).alineacion()));
                tabla.addCell(cel);
            }
            clara = !clara;
        }

        // Totales
        if (reporte.totales() != null && !reporte.totales().isEmpty()) {
            List<Celda> tot = reporte.totales();
            for (int i = 0; i < columnas; i++) {
                String txt = i < tot.size() ? tot.get(i).texto() : "";
                PdfPCell cel = new PdfPCell(new Phrase(txt, F_TOTAL));
                cel.setPadding(5f);
                cel.setBorderWidth(0);
                cel.setBorderWidthTop(1.2f);
                cel.setBorderColorTop(GOLD);
                cel.setHorizontalAlignment(alinear(reporte.columnas().get(i).alineacion()));
                tabla.addCell(cel);
            }
        }
        return tabla;
    }

    private int alinear(Reporte.Alineacion a) {
        return switch (a) {
            case DERECHA -> Element.ALIGN_RIGHT;
            case CENTRO  -> Element.ALIGN_CENTER;
            default      -> Element.ALIGN_LEFT;
        };
    }
}
