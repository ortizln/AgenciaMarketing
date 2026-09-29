package com.agencia.marketing.controller;

import com.agencia.marketing.dto.TareaDependenciaDTO;
import com.agencia.marketing.service.TareaDependenciaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tareas-dependencias")
public class TareaDependenciaController {

    @Autowired
    private TareaDependenciaService tareaDependenciaService;

    @GetMapping("/tarea/{tareaId}")
    public ResponseEntity<List<TareaDependenciaDTO>> getDependenciasDe(@PathVariable Long tareaId) {
        return ResponseEntity.ok(tareaDependenciaService.listarDependenciasDe(tareaId));
    }

    @GetMapping("/dependiente/{tareaId}")
    public ResponseEntity<List<TareaDependenciaDTO>> getDependientesDe(@PathVariable Long tareaId) {
        return ResponseEntity.ok(tareaDependenciaService.listarDependientesDe(tareaId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<TareaDependenciaDTO> agregar(@Valid @RequestBody TareaDependenciaDTO dto) {
        return ResponseEntity.ok(tareaDependenciaService.agregarDependencia(dto.getTareaId(), dto.getTareaDependienteId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        tareaDependenciaService.eliminarDependencia(id);
        return ResponseEntity.ok().build();
    }
}