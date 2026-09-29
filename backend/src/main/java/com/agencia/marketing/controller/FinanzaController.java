package com.agencia.marketing.controller;

import com.agencia.marketing.service.GastoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finanzas")
@PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
public class FinanzaController {

    @Autowired
    private GastoService gastoService;

    @GetMapping("/resumen/proyecto/{proyectoId}")
    public ResponseEntity<Map<String, Object>> resumenFinancieroProyecto(@PathVariable Long proyectoId) {
        return ResponseEntity.ok(gastoService.resumenFinancieroProyecto(proyectoId));
    }

    @GetMapping("/cuentas-por-cobrar")
    public ResponseEntity<List<Map<String, Object>>> cuentasPorCobrar() {
        return ResponseEntity.ok(gastoService.cuentasPorCobrar());
    }
}