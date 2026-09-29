package com.agencia.marketing.controller;

import com.agencia.marketing.dto.NotificacionDTO;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.service.NotificacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLEADO')")
    public ResponseEntity<List<NotificacionDTO>> misNotificaciones() {
        Usuario usuario = notificacionService.usuarioActual();
        if (usuario == null) {
            throw new RuntimeException("Usuario autenticado no encontrado");
        }
        return ResponseEntity.ok(notificacionService.listarPorUsuario(usuario.getId()));
    }

    @GetMapping("/no-leidas")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLEADO')")
    public ResponseEntity<List<NotificacionDTO>> noLeidas() {
        Usuario usuario = notificacionService.usuarioActual();
        if (usuario == null) {
            throw new RuntimeException("Usuario autenticado no encontrado");
        }
        return ResponseEntity.ok(notificacionService.listarNoLeidas(usuario.getId()));
    }

    @GetMapping("/count-no-leidas")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLEADO')")
    public ResponseEntity<Map<String, Long>> countNoLeidas() {
        Usuario usuario = notificacionService.usuarioActual();
        if (usuario == null) {
            throw new RuntimeException("Usuario autenticado no encontrado");
        }
        return ResponseEntity.ok(Map.of("noLeidas", notificacionService.countNoLeidas(usuario.getId())));
    }

    @PostMapping("/{id}/leida")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLEADO')")
    public ResponseEntity<NotificacionDTO> marcarLeida(@PathVariable Long id) {
        return ResponseEntity.ok(notificacionService.marcarLeida(id));
    }

    @PostMapping("/marcar-todas-leidas")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLEADO')")
    public ResponseEntity<Map<String, Integer>> marcarTodasLeidas() {
        Usuario usuario = notificacionService.usuarioActual();
        if (usuario == null) {
            throw new RuntimeException("Usuario autenticado no encontrado");
        }
        return ResponseEntity.ok(Map.of("marcadas", notificacionService.marcarTodasLeidas(usuario.getId())));
    }
}