package com.agencia.marketing.controller;

import com.agencia.marketing.dto.ProyectoDTO;
import com.agencia.marketing.service.ProyectoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proyectos")
public class ProyectoController {

    @Autowired
    private ProyectoService proyectoService;

    @GetMapping
    public ResponseEntity<List<ProyectoDTO>> getAllProyectos() {
        return ResponseEntity.ok(proyectoService.getAllProyectos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProyectoDTO> getProyectoById(@PathVariable Long id) {
        return ResponseEntity.ok(proyectoService.getProyectoById(id));
    }

    @PostMapping
    public ResponseEntity<ProyectoDTO> createProyecto(@Valid @RequestBody ProyectoDTO proyectoDTO) {
        return ResponseEntity.ok(proyectoService.createProyecto(proyectoDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProyectoDTO> updateProyecto(@PathVariable Long id, @Valid @RequestBody ProyectoDTO proyectoDTO) {
        return ResponseEntity.ok(proyectoService.updateProyecto(id, proyectoDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProyecto(@PathVariable Long id) {
        proyectoService.deleteProyecto(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<ProyectoDTO>> getProyectosByCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(proyectoService.getProyectosByCliente(clienteId));
    }
}
