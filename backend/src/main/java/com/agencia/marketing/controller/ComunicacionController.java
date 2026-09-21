package com.agencia.marketing.controller;

import com.agencia.marketing.dto.ComunicacionDTO;
import com.agencia.marketing.service.ComunicacionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comunicaciones")
public class ComunicacionController {

    @Autowired
    private ComunicacionService comunicacionService;

    @GetMapping
    public ResponseEntity<List<ComunicacionDTO>> getAllComunicaciones() {
        return ResponseEntity.ok(comunicacionService.getAllComunicaciones());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComunicacionDTO> getComunicacionById(@PathVariable Long id) {
        return ResponseEntity.ok(comunicacionService.getComunicacionById(id));
    }

    @PostMapping
    public ResponseEntity<ComunicacionDTO> createComunicacion(@Valid @RequestBody ComunicacionDTO comunicacionDTO) {
        return ResponseEntity.ok(comunicacionService.createComunicacion(comunicacionDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComunicacion(@PathVariable Long id) {
        comunicacionService.deleteComunicacion(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/tarea/{tareaId}")
    public ResponseEntity<List<ComunicacionDTO>> getComunicacionesByTarea(@PathVariable Long tareaId) {
        return ResponseEntity.ok(comunicacionService.getComunicacionesByTarea(tareaId));
    }

    @GetMapping("/proyecto/{proyectoId}")
    public ResponseEntity<List<ComunicacionDTO>> getComunicacionesByProyecto(@PathVariable Long proyectoId) {
        return ResponseEntity.ok(comunicacionService.getComunicacionesByProyecto(proyectoId));
    }
}
