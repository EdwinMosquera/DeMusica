package com.demusica.tienda.service;

import com.demusica.tienda.config.PagoConfig;
import com.demusica.tienda.model.*;
import com.demusica.tienda.repository.DetallePedidoRepository;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FacturaPdfService {

    private final DetallePedidoRepository detallePedidoRepository;
    private final PagoConfig pagoConfig;

    // ====== Colores marca ======
    private static final Color GOLD   = new Color(212, 175, 55);
    private static final Color DARK   = new Color(40, 40, 40);
    private static final Color GRAY   = new Color(120, 120, 120);
    private static final Color LIGHT  = new Color(245, 245, 245);

    // ====== Fuentes ======
    private static final Font F_TITLE   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, GOLD);
    private static final Font F_H2      = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, DARK);
    private static final Font F_LABEL   = FontFactory.getFont(FontFactory.HELVETICA, 9, GRAY);
    private static final Font F_VALUE   = FontFactory.getFont(FontFactory.HELVETICA, 10, DARK);
    private static final Font F_TH      = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
    private static final Font F_TD      = FontFactory.getFont(FontFactory.HELVETICA, 9, DARK);
    private static final Font F_TOTAL   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, DARK);
    private static final Font F_FOOTER  = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, GRAY);

    /**
     * Genera el PDF de un pedido como arreglo de bytes.
     * Toma TODOS los detalles del pedido y muestra desglose con IVA.
     */
    public byte[] generar(Pedido pedido) {
        List<DetallePedido> detalles =
                detallePedidoRepository.findByPedido_IdPedidoPed(pedido.getIdPedidoPed());

        if (detalles.isEmpty()) {
            throw new IllegalStateException("El pedido no tiene detalles");
        }

        // La factura viene desde cualquier detalle (todos apuntan a la misma)
        Factura factura = detalles.get(0).getFactura();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.LETTER, 50, 50, 50, 50);
            PdfWriter.getInstance(doc, out);
            doc.open();

            // === Encabezado ===
            agregarEncabezado(doc, pedido, factura);

            // === Datos del cliente ===
            doc.add(crearBloqueCliente(pedido));

            // === Tabla de productos ===
            doc.add(crearTablaProductos(detalles));

            // === Totales ===
            doc.add(crearTablaTotales(factura));

            // === Pie ===
            agregarPie(doc);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando PDF", e);
        }
    }

    // ----------- bloques -----------

    private void agregarEncabezado(Document doc, Pedido p, Factura f) throws DocumentException {
        PdfPTable head = new PdfPTable(2);
        head.setWidthPercentage(100);
        head.setWidths(new float[]{2.5f, 1.5f});

        // Izq: marca
        PdfPCell izq = new PdfPCell();
        izq.setBorder(Rectangle.NO_BORDER);
        izq.addElement(new Paragraph("DeMusica", F_TITLE));
        izq.addElement(new Paragraph("Tienda de instrumentos musicales", F_LABEL));
        if (pagoConfig.getWhatsapp() != null) {
            izq.addElement(new Paragraph("WhatsApp: +" + pagoConfig.getWhatsapp(), F_LABEL));
        }
        head.addCell(izq);

        // Der: numero de factura
        PdfPCell der = new PdfPCell();
        der.setBorder(Rectangle.NO_BORDER);
        der.setHorizontalAlignment(Element.ALIGN_RIGHT);
        Paragraph titulo = new Paragraph("FACTURA DE VENTA", F_H2);
        titulo.setAlignment(Element.ALIGN_RIGHT);
        der.addElement(titulo);

        Paragraph nFac = new Paragraph("No. " + String.format("%06d", f.getNumeroFacturaFac()), F_VALUE);
        nFac.setAlignment(Element.ALIGN_RIGHT);
        der.addElement(nFac);

        Paragraph pedid = new Paragraph("Pedido #" + p.getIdPedidoPed(), F_LABEL);
        pedid.setAlignment(Element.ALIGN_RIGHT);
        der.addElement(pedid);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Paragraph fecha = new Paragraph("Fecha: " + f.getFechaEmisionFac().format(fmt), F_LABEL);
        fecha.setAlignment(Element.ALIGN_RIGHT);
        der.addElement(fecha);
        head.addCell(der);

        doc.add(head);

        // Linea separadora dorada
        LineSeparator linea = new LineSeparator();
        linea.setLineColor(GOLD);
        linea.setLineWidth(2f);
        Paragraph sep = new Paragraph();
        sep.setSpacingBefore(8);
        sep.setSpacingAfter(15);
        sep.add(new Chunk(linea));
        doc.add(sep);
    }

    private PdfPTable crearBloqueCliente(Pedido p) {
        Cliente c = p.getCliente();
        Persona per = c.getPersona();

        PdfPTable t = new PdfPTable(2);
        t.setWidthPercentage(100);
        t.setSpacingAfter(15);

        t.addCell(celdaSimple("FACTURAR A", F_LABEL, true));
        t.addCell(celdaSimple("CONTACTO", F_LABEL, true));

        StringBuilder izq = new StringBuilder();
        izq.append(per.getNombreCompleto()).append("\n");
        izq.append("Doc: ").append(c.getDocumentoCli()).append("\n");
        if (c.getDireccionCli() != null && !c.getDireccionCli().isBlank()) {
            izq.append(c.getDireccionCli()).append("\n");
        }
        t.addCell(celdaSimple(izq.toString(), F_VALUE, false));

        StringBuilder der = new StringBuilder();
        der.append(per.getCorreoPerso()).append("\n");
        if (per.getTelefonoPerso() != null) {
            der.append("Tel: ").append(per.getTelefonoPerso()).append("\n");
        }
        t.addCell(celdaSimple(der.toString(), F_VALUE, false));

        return t;
    }

    private PdfPCell celdaSimple(String texto, Font font, boolean esHeader) {
        PdfPCell c = new PdfPCell(new Phrase(texto, font));
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(4);
        if (esHeader) {
            c.setPaddingBottom(2);
        }
        return c;
    }

    private PdfPTable crearTablaProductos(List<DetallePedido> detalles) throws DocumentException {
        // La columna de descuento solo se muestra si alguna linea trae descuento,
        // para que una factura sin descuentos se vea igual que siempre.
        boolean hayDescuento = detalles.stream()
                .map(DetallePedido::getDescuentoDet)
                .anyMatch(d -> d != null && d.signum() > 0);

        PdfPTable t = hayDescuento
                ? new PdfPTable(new float[]{4f, 1f, 1.5f, 1.5f, 1.5f})
                : new PdfPTable(new float[]{4f, 1f, 1.5f, 1.5f});
        t.setWidthPercentage(100);
        t.setSpacingAfter(10);

        String[] encabezados = hayDescuento
                ? new String[]{"Producto", "Cant.", "Precio Unit.", "Dcto.", "Subtotal"}
                : new String[]{"Producto", "Cant.", "Precio Unit.", "Subtotal"};

        // Cabecera
        for (String h : encabezados) {
            PdfPCell c = new PdfPCell(new Phrase(h, F_TH));
            c.setBackgroundColor(DARK);
            c.setPadding(8);
            c.setBorderColor(DARK);
            if (!h.equals("Producto")) c.setHorizontalAlignment(Element.ALIGN_RIGHT);
            t.addCell(c);
        }

        // Filas
        boolean alterno = false;
        for (DetallePedido d : detalles) {
            Color bg = alterno ? LIGHT : Color.WHITE;
            alterno = !alterno;

            BigDecimal precioUnit = d.getPrecioUnitarioDet();
            BigDecimal descuento  = d.getDescuentoDet() == null ? BigDecimal.ZERO : d.getDescuentoDet();
            // getSubtotal() ya resta el descuento (que va en pesos)
            BigDecimal sub = d.getSubtotal();

            t.addCell(celdaTabla(d.getProducto().getNombrePro(), bg, Element.ALIGN_LEFT));
            t.addCell(celdaTabla(String.valueOf(d.getCantidadDet()), bg, Element.ALIGN_RIGHT));
            t.addCell(celdaTabla(formatoMoneda(precioUnit), bg, Element.ALIGN_RIGHT));
            if (hayDescuento) {
                t.addCell(celdaTabla("-" + formatoMoneda(descuento), bg, Element.ALIGN_RIGHT));
            }
            t.addCell(celdaTabla(formatoMoneda(sub), bg, Element.ALIGN_RIGHT));
        }
        return t;
    }

    private PdfPCell celdaTabla(String texto, Color bg, int align) {
        PdfPCell c = new PdfPCell(new Phrase(texto, F_TD));
        c.setBackgroundColor(bg);
        c.setPadding(7);
        c.setHorizontalAlignment(align);
        c.setBorderColor(new Color(230, 230, 230));
        return c;
    }

    private PdfPTable crearTablaTotales(Factura f) throws DocumentException {
        PdfPTable wrap = new PdfPTable(2);
        wrap.setWidthPercentage(100);
        wrap.setWidths(new float[]{1f, 1f});

        // celda vacia izquierda
        PdfPCell vacio = new PdfPCell();
        vacio.setBorder(Rectangle.NO_BORDER);
        wrap.addCell(vacio);

        // tabla de totales a la derecha
        PdfPTable t = new PdfPTable(2);
        t.setWidths(new float[]{1.3f, 1f});

        agregarFilaTotal(t, "Subtotal:",       formatoMoneda(f.getSubtotalFac()), F_VALUE, false);
        agregarFilaTotal(t, "IVA 19%:",        formatoMoneda(f.getImpuestoFac()),  F_VALUE, false);
        agregarFilaTotal(t, "TOTAL A PAGAR:",  formatoMoneda(f.getTotalFac()),     F_TOTAL, true);

        PdfPCell wTot = new PdfPCell(t);
        wTot.setBorder(Rectangle.NO_BORDER);
        wrap.addCell(wTot);
        return wrap;
    }

    private void agregarFilaTotal(PdfPTable t, String label, String valor,
                                  Font font, boolean destacar) {
        PdfPCell lbl = new PdfPCell(new Phrase(label, font));
        lbl.setBorder(Rectangle.NO_BORDER);
        lbl.setPaddingTop(5);
        lbl.setPaddingBottom(5);
        if (destacar) {
            lbl.setBackgroundColor(GOLD);
            lbl.setPaddingLeft(10);
        }
        t.addCell(lbl);

        PdfPCell val = new PdfPCell(new Phrase(valor, font));
        val.setBorder(Rectangle.NO_BORDER);
        val.setHorizontalAlignment(Element.ALIGN_RIGHT);
        val.setPaddingTop(5);
        val.setPaddingBottom(5);
        if (destacar) {
            val.setBackgroundColor(GOLD);
            val.setPaddingRight(10);
        }
        t.addCell(val);
    }

    private void agregarPie(Document doc) throws DocumentException {
        Paragraph espacio = new Paragraph(" ");
        espacio.setSpacingBefore(20);
        doc.add(espacio);

        Paragraph nota = new Paragraph(
                "Este documento es un comprobante interno de pedido. " +
                        "No constituye factura electronica DIAN. " +
                        "Para soporte: " + (pagoConfig.getWhatsapp() != null ? "+" + pagoConfig.getWhatsapp() : "WhatsApp"),
                F_FOOTER);
        nota.setAlignment(Element.ALIGN_CENTER);
        doc.add(nota);

        Paragraph gracias = new Paragraph("Gracias por tu compra", F_H2);
        gracias.setAlignment(Element.ALIGN_CENTER);
        gracias.setSpacingBefore(8);
        doc.add(gracias);
    }

    private String formatoMoneda(BigDecimal n) {
        if (n == null) return "$0";
        return String.format("$%,.0f", n.doubleValue());
    }
}
