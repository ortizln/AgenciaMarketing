package com.agencia.marketing.controller;

import com.agencia.marketing.dto.ServicioDTO;
import com.agencia.marketing.service.ServicioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    @Autowired
    private ServicioService servicioService;

    @GetMapping
    public ResponseEntity<List<ServicioDTO>> getAllServicios(
            @RequestParam(value = "activos", required = false) Boolean activos) {
        return ResponseEntity.ok(servicioService.getAllServicios(activos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServicioDTO> getServicioById(@PathVariable Long id) {
        return ResponseEntity.ok(servicioService.getServicioById(id));
    }

    @PostMapping
    public ResponseEntity<ServicioDTO> createServicio(@Valid @RequestBody ServicioDTO dto) {
        return ResponseEntity.ok(servicioService.createServicio(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServicioDTO> updateServicio(@PathVariable Long id, @Valid @RequestBody ServicioDTO dto) {
        return ResponseEntity.ok(servicioService.updateServicio(id, dto));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Void> toggleActivo(@PathVariable Long id) {
        servicioService.toggleActivo(id);
        return ResponseEntity.ok().build();
    }
}