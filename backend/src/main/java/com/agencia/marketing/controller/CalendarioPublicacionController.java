package com.agencia.marketing.controller;

import com.agencia.marketing.dto.CalendarioPublicacionDTO;
import com.agencia.marketing.dto.CalendarioPublicacionRequest;
import com.agencia.marketing.service.CalendarioPublicacionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/calendario")
public class CalendarioPublicacionController {

    @Autowired
    private CalendarioPublicacionService calendarioPublicacionService;

    @GetMapping
    public ResponseEntity<List<CalendarioPublicacionDTO>> listar(
            @RequestParam(required = false) Long proyectoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String estado) {
        return ResponseEntity.ok(calendarioPublicacionService.listar(proyectoId, desde, hasta, estado));
    }

    @GetMapping("/estados")
    public ResponseEntity<Map<String, Long>> countPorEstado() {
        return ResponseEntity.ok(calendarioPublicacionService.countPorEstado());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CalendarioPublicacionDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(calendarioPublicacionService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<CalendarioPublicacionDTO> crear(@Valid @RequestBody CalendarioPublicacionRequest request) {
        return ResponseEntity.ok(calendarioPublicacionService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<CalendarioPublicacionDTO> actualizar(@PathVariable Long id,
                                                              @Valid @RequestBody CalendarioPublicacionRequest request) {
        return ResponseEntity.ok(calendarioPublicacionService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        calendarioPublicacionService.eliminar(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/publicar")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<CalendarioPublicacionDTO> publicar(@PathVariable Long id) {
        return ResponseEntity.ok(calendarioPublicacionService.publicar(id));
    }

    @PostMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<CalendarioPublicacionDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(calendarioPublicacionService.cancelar(id));
    }
}