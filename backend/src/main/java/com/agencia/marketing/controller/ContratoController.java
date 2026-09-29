package com.agencia.marketing.controller;

import com.agencia.marketing.dto.ContratoDTO;
import com.agencia.marketing.service.ContratoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/contratos")
public class ContratoController {

    @Autowired
    private ContratoService contratoService;

    @GetMapping
    public ResponseEntity<List<ContratoDTO>> listar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Long proyectoId,
            @RequestParam(required = false) Long clienteId) {
        return ResponseEntity.ok(contratoService.listar(estado, proyectoId, clienteId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContratoDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(contratoService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ContratoDTO> crear(@RequestBody ContratoDTO dto) {
        return ResponseEntity.ok(contratoService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ContratoDTO> actualizar(@PathVariable Long id, @RequestBody ContratoDTO dto) {
        return ResponseEntity.ok(contratoService.actualizar(id, dto));
    }

    @PostMapping("/{id}/activar")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ContratoDTO> activar(@PathVariable Long id) {
        return ResponseEntity.ok(contratoService.activar(id));
    }

    @PostMapping("/{id}/completar")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ContratoDTO> completar(@PathVariable Long id) {
        return ResponseEntity.ok(contratoService.completar(id));
    }

    @PostMapping("/{id}/firmar")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ContratoDTO> firmar(@PathVariable Long id,
                                              @RequestParam(required = false)
                                              @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFirma) {
        return ResponseEntity.ok(contratoService.firmar(id, fechaFirma));
    }

    @PostMapping("/{id}/cancelar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContratoDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(contratoService.cancelar(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        contratoService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}