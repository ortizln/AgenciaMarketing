package com.agencia.marketing.controller;

import com.agencia.marketing.dto.PlantillaProyectoDTO;
import com.agencia.marketing.service.PlantillaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plantillas")
public class PlantillaController {

    @Autowired
    private PlantillaService plantillaService;

    @GetMapping
    public ResponseEntity<List<PlantillaProyectoDTO>> getAllPlantillas(
            @RequestParam(value = "activos", required = false) Boolean activos) {
        return ResponseEntity.ok(plantillaService.getAllPlantillas(activos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlantillaProyectoDTO> getPlantillaById(@PathVariable Long id) {
        return ResponseEntity.ok(plantillaService.getPlantillaById(id));
    }

    @PostMapping
    public ResponseEntity<PlantillaProyectoDTO> createPlantilla(@Valid @RequestBody PlantillaProyectoDTO dto) {
        return ResponseEntity.ok(plantillaService.createPlantilla(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlantillaProyectoDTO> updatePlantilla(@PathVariable Long id, @Valid @RequestBody PlantillaProyectoDTO dto) {
        return ResponseEntity.ok(plantillaService.updatePlantilla(id, dto));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Void> toggleActivo(@PathVariable Long id) {
        plantillaService.toggleActivo(id);
        return ResponseEntity.ok().build();
    }
}