package com.agencia.marketing.controller;

import com.agencia.marketing.dto.ContratoDTO;
import com.agencia.marketing.dto.CotizacionDTO;
import com.agencia.marketing.service.ContratoService;
import com.agencia.marketing.service.CotizacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cotizaciones")
public class CotizacionController {

    @Autowired
    private CotizacionService cotizacionService;

    @Autowired
    private ContratoService contratoService;

    @GetMapping
    public ResponseEntity<List<CotizacionDTO>> listar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Long proyectoId,
            @RequestParam(required = false) Long clienteId) {
        return ResponseEntity.ok(cotizacionService.listar(estado, proyectoId, clienteId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CotizacionDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(cotizacionService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<CotizacionDTO> crear(@RequestBody CotizacionDTO dto) {
        return ResponseEntity.ok(cotizacionService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<CotizacionDTO> actualizar(@PathVariable Long id, @RequestBody CotizacionDTO dto) {
        return ResponseEntity.ok(cotizacionService.actualizar(id, dto));
    }

    @PostMapping("/marcar-vencidas")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Integer> marcarVencidas() {
        return ResponseEntity.ok(cotizacionService.marcarVencidas());
    }

    @PostMapping("/{id}/enviar")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<CotizacionDTO> enviar(@PathVariable Long id) {
        return ResponseEntity.ok(cotizacionService.enviar(id));
    }

    @PostMapping("/{id}/aceptar")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<CotizacionDTO> aceptar(@PathVariable Long id) {
        return ResponseEntity.ok(cotizacionService.aceptar(id));
    }

    @PostMapping("/{id}/rechazar")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<CotizacionDTO> rechazar(@PathVariable Long id) {
        return ResponseEntity.ok(cotizacionService.rechazar(id));
    }

    @PostMapping("/{id}/cancelar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CotizacionDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(cotizacionService.cancelar(id));
    }

    @PostMapping("/{id}/duplicar")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<CotizacionDTO> duplicar(@PathVariable Long id) {
        return ResponseEntity.ok(cotizacionService.duplicar(id));
    }

    @PostMapping("/{id}/convertir-contrato")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ContratoDTO> convertirEnContrato(@PathVariable Long id) {
        Long contratoId = cotizacionService.convertirEnContrato(id).getId();
        return ResponseEntity.ok(contratoService.getById(contratoId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        cotizacionService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}