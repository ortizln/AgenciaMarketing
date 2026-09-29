package com.agencia.marketing.controller;

import com.agencia.marketing.service.AnaliticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analitica")
@PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
public class AnaliticaController {

    @Autowired
    private AnaliticaService analiticaService;

    @GetMapping("/serie-temporal")
    public ResponseEntity<List<Map<String, Object>>> serieTemporal(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false, defaultValue = "MES") String periodo) {
        return ResponseEntity.ok(analiticaService.serieTemporal(desde, hasta, periodo));
    }

    @GetMapping("/tareas-por-estado")
    public ResponseEntity<List<Map<String, Object>>> tareasPorEstado(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(analiticaService.tareasPorEstado(desde, hasta));
    }

    @GetMapping("/top-servicios-rentabilidad")
    public ResponseEntity<List<Map<String, Object>>> topServiciosRentabilidad(
            @RequestParam(defaultValue = "10") int limite) {
        return ResponseEntity.ok(analiticaService.topServiciosRentabilidad(limite));
    }

    @GetMapping("/ticket-promedio")
    public ResponseEntity<Map<String, Object>> ticketPromedio(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(analiticaService.ticketPromedio(desde, hasta));
    }

    @GetMapping("/lead-time")
    public ResponseEntity<Map<String, Object>> leadTime(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(analiticaService.leadTime(desde, hasta));
    }

    @GetMapping("/horas-proyecto")
    public ResponseEntity<List<Map<String, Object>>> horasProyecto(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(analiticaService.horasProyecto(desde, hasta));
    }

    @GetMapping("/kpis")
    public ResponseEntity<Map<String, Object>> kpis() {
        return ResponseEntity.ok(analiticaService.kpis());
    }

    @GetMapping("/top-clientes")
    public ResponseEntity<List<Map<String, Object>>> topClientes(
            @RequestParam(defaultValue = "10") int limite) {
        return ResponseEntity.ok(analiticaService.topClientes(limite));
    }
}