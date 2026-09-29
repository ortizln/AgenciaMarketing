package com.agencia.marketing.controller;

import com.agencia.marketing.dto.RegistroTiempoDTO;
import com.agencia.marketing.service.RegistroTiempoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tiempo")
@PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLEADO')")
public class RegistroTiempoController {

    @Autowired
    private RegistroTiempoService registroTiempoService;

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<RegistroTiempoDTO>> getByUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(registroTiempoService.listarPorUsuario(usuarioId));
    }

    @GetMapping("/tarea/{tareaId}")
    public ResponseEntity<List<RegistroTiempoDTO>> getByTarea(@PathVariable Long tareaId) {
        return ResponseEntity.ok(registroTiempoService.listarPorTarea(tareaId));
    }

    @PostMapping("/iniciar")
    public ResponseEntity<RegistroTiempoDTO> iniciar(@Valid @RequestBody RegistroTiempoDTO dto) {
        return ResponseEntity.ok(registroTiempoService.iniciarRegistro(dto.getTareaId()));
    }

    @PostMapping("/finalizar/{registroId}")
    public ResponseEntity<RegistroTiempoDTO> finalizar(@PathVariable Long registroId) {
        return ResponseEntity.ok(registroTiempoService.finalizarRegistro(registroId));
    }

    @PostMapping("/cancelar/{registroId}")
    public ResponseEntity<RegistroTiempoDTO> cancelar(@PathVariable Long registroId) {
        return ResponseEntity.ok(registroTiempoService.cancelarRegistro(registroId));
    }

    @GetMapping("/activo")
    public ResponseEntity<Map<String, Boolean>> activo() {
        return ResponseEntity.ok(Map.of("activo", registroTiempoService.esActivoUsuarioActual()));
    }
}