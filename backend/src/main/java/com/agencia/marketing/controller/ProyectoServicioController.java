package com.agencia.marketing.controller;

import com.agencia.marketing.dto.ProyectoDTO;
import com.agencia.marketing.dto.ProyectoServicioDTO;
import com.agencia.marketing.service.ProyectoServicioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proyectos/{proyectoId}/servicios")
public class ProyectoServicioController {

    @Autowired
    private ProyectoServicioService proyectoServicioService;

    @GetMapping
    public ResponseEntity<List<ProyectoServicioDTO>> getServiciosByProyecto(@PathVariable Long proyectoId) {
        return ResponseEntity.ok(proyectoServicioService.getServiciosByProyecto(proyectoId));
    }

    @PostMapping
    public ResponseEntity<ProyectoServicioDTO> asignarServicio(
            @PathVariable Long proyectoId, @Valid @RequestBody ProyectoServicioDTO dto) {
        dto.setProyectoId(proyectoId);
        return ResponseEntity.ok(proyectoServicioService.asignarServicio(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProyectoServicioDTO> actualizarAsignacion(
            @PathVariable Long proyectoId, @PathVariable Long id, @Valid @RequestBody ProyectoServicioDTO dto) {
        return ResponseEntity.ok(proyectoServicioService.actualizarAsignacion(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> quitarServicio(@PathVariable Long proyectoId, @PathVariable Long id) {
        proyectoServicioService.quitarServicio(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/rentabilidad")
    public ResponseEntity<ProyectoDTO> getRentabilidad(@PathVariable Long proyectoId) {
        return ResponseEntity.ok(proyectoServicioService.getRentabilidadProyecto(proyectoId));
    }
}