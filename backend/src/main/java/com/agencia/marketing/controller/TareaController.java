package com.agencia.marketing.controller;

import com.agencia.marketing.dto.TareaDTO;
import com.agencia.marketing.entity.Tarea;
import com.agencia.marketing.service.TareaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tareas")
public class TareaController {

    @Autowired
    private TareaService tareaService;

    @GetMapping
    public ResponseEntity<List<TareaDTO>> getAllTareas() {
        return ResponseEntity.ok(tareaService.getAllTareas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TareaDTO> getTareaById(@PathVariable Long id) {
        return ResponseEntity.ok(tareaService.getTareaById(id));
    }

    @PostMapping
    public ResponseEntity<TareaDTO> createTarea(@Valid @RequestBody TareaDTO tareaDTO) {
        return ResponseEntity.ok(tareaService.createTarea(tareaDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TareaDTO> updateTarea(@PathVariable Long id, @Valid @RequestBody TareaDTO tareaDTO) {
        return ResponseEntity.ok(tareaService.updateTarea(id, tareaDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTarea(@PathVariable Long id) {
        tareaService.deleteTarea(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/proyecto/{proyectoId}")
    public ResponseEntity<List<TareaDTO>> getTareasByProyecto(@PathVariable Long proyectoId) {
        return ResponseEntity.ok(tareaService.getTareasByProyecto(proyectoId));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<TareaDTO>> getTareasByUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(tareaService.getTareasByUsuario(usuarioId));
    }

    @GetMapping("/usuario/{usuarioId}/estado/{estado}")
    public ResponseEntity<List<TareaDTO>> getTareasByUsuarioAndEstado(
            @PathVariable Long usuarioId, @PathVariable Tarea.Estado estado) {
        return ResponseEntity.ok(tareaService.getTareasByUsuarioAndEstado(usuarioId, estado));
    }
}
