package com.agencia.marketing.controller;

import com.agencia.marketing.dto.GastoDTO;
import com.agencia.marketing.service.GastoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/gastos")
@PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
public class GastoController {

    @Autowired
    private GastoService gastoService;

    @GetMapping
    public ResponseEntity<List<GastoDTO>> listar() {
        return ResponseEntity.ok(gastoService.listar());
    }

    @GetMapping("/proyecto/{proyectoId}")
    public ResponseEntity<List<GastoDTO>> listarPorProyecto(@PathVariable Long proyectoId) {
        return ResponseEntity.ok(gastoService.listarPorProyecto(proyectoId));
    }

    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<GastoDTO>> listarPorCategoria(@PathVariable String categoria) {
        return ResponseEntity.ok(gastoService.listarPorCategoria(categoria));
    }

    @GetMapping("/fecha")
    public ResponseEntity<List<GastoDTO>> listarPorFecha(
            @RequestParam("desde") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam("hasta") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(gastoService.listarPorFechaBetween(desde, hasta));
    }

    @PostMapping
    public ResponseEntity<GastoDTO> crear(@Valid @RequestBody GastoDTO dto) {
        return ResponseEntity.ok(gastoService.crear(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GastoDTO> actualizar(@PathVariable Long id, @Valid @RequestBody GastoDTO dto) {
        return ResponseEntity.ok(gastoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        gastoService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}