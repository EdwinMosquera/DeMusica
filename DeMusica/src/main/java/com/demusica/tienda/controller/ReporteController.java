package com.demusica.tienda.controller;

import com.demusica.tienda.dto.reporte.FiltroReporte;
import com.demusica.tienda.dto.reporte.Reporte;
import com.demusica.tienda.service.ReporteCsvService;
import com.demusica.tienda.service.ReportePdfService;
import com.demusica.tienda.service.ReporteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Pantallas y exportaciones de los reportes.
 *
 * Una sola ruta para los permisos: /admin/reportes (los accesos se configuran
 * en /admin/accesos como con cualquier otra ruta del menu).
 */
@Controller
@RequestMapping("/admin/reportes")
public class ReporteController {

    private final ReporteService reporteService;
    private final ReportePdfService reportePdfService;
    private final ReporteCsvService reporteCsvService;

    public ReporteController(ReporteService reporteService,
                             ReportePdfService reportePdfService,
                             ReporteCsvService reporteCsvService) {
        this.reporteService = reporteService;
        this.reportePdfService = reportePdfService;
        this.reporteCsvService = reporteCsvService;
    }

    /** Listado de los reportes disponibles. */
    @GetMapping
    public String indice(Model model) {
        model.addAttribute("reportes", ReporteService.DISPONIBLES);
        model.addAttribute("titulo", "Reportes");
        return "admin/reportes/indice";
    }

    /** Un reporte en pantalla, con sus filtros. */
    @GetMapping("/{clave}")
    public String ver(@PathVariable String clave,
                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                      @RequestParam(required = false) String agrupar,
                      @RequestParam(required = false) Integer limite,
                      @RequestParam(required = false) Integer minimo,
                      Model model) {

        if (!reporteService.existe(clave)) {
            return "redirect:/admin/reportes";
        }

        FiltroReporte pedido = new FiltroReporte(desde, hasta, agrupar, limite, minimo);
        FiltroReporte usado  = pedido.conDefectos(clave);
        Reporte reporte      = reporteService.generar(clave, pedido);

        model.addAttribute("reporte", reporte);
        model.addAttribute("filtro", usado);
        model.addAttribute("reportes", ReporteService.DISPONIBLES);
        model.addAttribute("titulo", reporte.titulo());
        return "admin/reportes/ver";
    }

    /** El mismo reporte en PDF. */
    @GetMapping("/{clave}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable String clave,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                      @RequestParam(required = false) String agrupar,
                                      @RequestParam(required = false) Integer limite,
                                      @RequestParam(required = false) Integer minimo,
                                      Principal principal) {

        if (!reporteService.existe(clave)) {
            return ResponseEntity.notFound().build();
        }
        Reporte reporte = reporteService.generar(clave,
                new FiltroReporte(desde, hasta, agrupar, limite, minimo));

        byte[] pdf = reportePdfService.generar(reporte,
                principal == null ? null : principal.getName());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline()
                .filename(nombreArchivo(clave, "pdf")).build());
        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    /** El mismo reporte en CSV, para abrirlo en Excel. */
    @GetMapping("/{clave}/csv")
    public ResponseEntity<byte[]> csv(@PathVariable String clave,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                      @RequestParam(required = false) String agrupar,
                                      @RequestParam(required = false) Integer limite,
                                      @RequestParam(required = false) Integer minimo) {

        if (!reporteService.existe(clave)) {
            return ResponseEntity.notFound().build();
        }
        Reporte reporte = reporteService.generar(clave,
                new FiltroReporte(desde, hasta, agrupar, limite, minimo));

        byte[] csv = reporteCsvService.generar(reporte);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(nombreArchivo(clave, "csv")).build());
        return new ResponseEntity<>(csv, headers, HttpStatus.OK);
    }

    private String nombreArchivo(String clave, String extension) {
        String sello = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm"));
        return "DeMusica-" + clave + "-" + sello + "." + extension;
    }
}
