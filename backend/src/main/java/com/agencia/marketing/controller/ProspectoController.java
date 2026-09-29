package com.agencia.marketing.controller;

import com.agencia.marketing.dto.ProspectoDTO;
import com.agencia.marketing.service.ProspectoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prospectos")
public class ProspectoController {

    @Autowired
    private ProspectoService prospectoService;

    @GetMapping
    public ResponseEntity<List<ProspectoDTO>> listar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Long asignadoAId) {
        return ResponseEntity.ok(prospectoService.listar(estado, asignadoAId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProspectoDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(prospectoService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ProspectoDTO> crear(@RequestBody ProspectoDTO dto) {
        return ResponseEntity.ok(prospectoService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ProspectoDTO> actualizar(@PathVariable Long id, @RequestBody ProspectoDTO dto) {
        return ResponseEntity.ok(prospectoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        prospectoService.eliminar(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/kpis")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Map<String, Object>> kpis() {
        return ResponseEntity.ok(Map.of(
                "countPorEstado", prospectoService.countPorEstado(),
                "tazaConversion", prospectoService.tazaConversion(),
                "pipelineTotal", prospectoService.pipelineTotal()
        ));
    }

    @GetMapping("/convertir-a-cotizacion/check")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Map<String, Object>> checkConvertible(
            @RequestParam Long prospectoId) {
        ProspectoDTO prospecto = prospectoService.getById(prospectoId);
        boolean convertible = prospecto != null
                && prospecto.getEstado() != null
                && prospecto.getEstado() != com.agencia.marketing.entity.Prospecto.Estado.GANADO
                && prospecto.getEstado() != com.agencia.marketing.entity.Prospecto.Estado.INACTIVO;
        return ResponseEntity.ok(Map.of(
                "prospectoId", prospectoId,
                "convertible", convertible,
                "estado", prospecto != null ? prospecto.getEstado() : null
        ));
    }
}