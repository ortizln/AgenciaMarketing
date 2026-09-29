package com.agencia.marketing.controller;

import com.agencia.marketing.dto.PortalCalendarioDTO;
import com.agencia.marketing.dto.PortalEntregableDTO;
import com.agencia.marketing.dto.PortalPagoDTO;
import com.agencia.marketing.dto.PortalProyectoDTO;
import com.agencia.marketing.dto.PortalResumenDTO;
import com.agencia.marketing.dto.PortalRevisionDTO;
import com.agencia.marketing.service.PortalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portal")
public class PortalController {

    @Autowired
    private PortalService portalService;

    @GetMapping("/resumen")
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN','MANAGER')")
    public ResponseEntity<PortalResumenDTO> resumen(@RequestParam(value = "clienteId", required = false) Long clienteId) {
        return ResponseEntity.ok(portalService.resumen(clienteId));
    }

    @GetMapping("/proyectos")
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN','MANAGER')")
    public ResponseEntity<List<PortalProyectoDTO>> proyectos(
            @RequestParam(value = "clienteId", required = false) Long clienteId) {
        return ResponseEntity.ok(portalService.proyectos(clienteId));
    }

    @GetMapping("/entregables")
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN','MANAGER')")
    public ResponseEntity<List<PortalEntregableDTO>> entregables(
            @RequestParam(value = "clienteId", required = false) Long clienteId,
            @RequestParam(value = "proyectoId", required = false) Long proyectoId) {
        return ResponseEntity.ok(portalService.entregables(clienteId, proyectoId));
    }

    @GetMapping("/revisiones-pendientes")
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN','MANAGER')")
    public ResponseEntity<List<PortalRevisionDTO>> revisionesPendientes(
            @RequestParam(value = "clienteId", required = false) Long clienteId) {
        return ResponseEntity.ok(portalService.revisionesPendientes(clienteId));
    }

    @GetMapping("/pagos")
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN','MANAGER')")
    public ResponseEntity<List<PortalPagoDTO>> pagos(
            @RequestParam(value = "clienteId", required = false) Long clienteId) {
        return ResponseEntity.ok(portalService.pagos(clienteId));
    }

    @GetMapping("/calendario")
    @PreAuthorize("hasAnyRole('CLIENTE','ADMIN','MANAGER')")
    public ResponseEntity<List<PortalCalendarioDTO>> calendario(
            @RequestParam(value = "clienteId", required = false) Long clienteId) {
        return ResponseEntity.ok(portalService.calendario(clienteId));
    }

    @PostMapping("/entregables/{id}/aprobar")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<PortalRevisionDTO> aprobar(@PathVariable Long id) {
        return ResponseEntity.ok(portalService.aprobarEntrega(id));
    }

    @PostMapping("/entregables/{id}/solicitar-cambios")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<PortalRevisionDTO> solicitarCambios(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String comentario = body != null ? body.get("comentario") : null;
        return ResponseEntity.ok(portalService.solicitarCambiosEntrega(id, comentario));
    }
}