package com.agencia.marketing.controller;

import com.agencia.marketing.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reportes")
@PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @GetMapping("/financiero/export")
    public ResponseEntity<String> exportarFinanciero(
            @RequestParam(required = false) Long proyectoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false, defaultValue = "CSV") String formato) {
        boolean esCsv = !"PDF".equalsIgnoreCase(formato);
        String contenido;
        String filename;
        MediaType mediaType;
        if (esCsv) {
            contenido = reporteService.financieroCSV(proyectoId, desde, hasta);
            filename = "reporte_financiero.csv";
            mediaType = MediaType.parseMediaType("text/csv");
        } else {
            contenido = reporteService.financieroHTML(proyectoId, desde, hasta);
            filename = "reporte_financiero.html";
            mediaType = MediaType.TEXT_HTML;
        }
        return descargar(contenido, filename, mediaType);
    }

    @GetMapping("/cuentas-cobrar/export")
    public ResponseEntity<String> exportarCuentasCobrar(
            @RequestParam(required = false, defaultValue = "CSV") String formato) {
        boolean esCsv = !"PDF".equalsIgnoreCase(formato);
        String contenido;
        String filename;
        MediaType mediaType;
        if (esCsv) {
            contenido = reporteService.cuentasCobrarCSV();
            filename = "cuentas_cobrar.csv";
            mediaType = MediaType.parseMediaType("text/csv");
        } else {
            contenido = reporteService.cuentasCobrarHTML();
            filename = "cuentas_cobrar.html";
            mediaType = MediaType.TEXT_HTML;
        }
        return descargar(contenido, filename, mediaType);
    }

    private ResponseEntity<String> descargar(String contenido, String filename, MediaType mediaType) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType);
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        return new ResponseEntity<>(contenido, headers, HttpStatus.OK);
    }
}