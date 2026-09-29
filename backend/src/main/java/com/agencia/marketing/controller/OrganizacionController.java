package com.agencia.marketing.controller;

import com.agencia.marketing.dto.OrganizacionDTO;
import com.agencia.marketing.dto.OrganizacionRequest;
import com.agencia.marketing.dto.OrganizacionResumenDTO;
import com.agencia.marketing.entity.Organizacion;
import com.agencia.marketing.service.OrganizacionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizaciones")
public class OrganizacionController {

    @Autowired
    private OrganizacionService organizacionService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrganizacionDTO>> listar() {
        return ResponseEntity.ok(organizacionService.listar());
    }

    @GetMapping("/mi-organizacion")
    public ResponseEntity<OrganizacionDTO> miOrganizacion() {
        Organizacion org = organizacionService.obtenerOrganizacionActiva();
        return ResponseEntity.ok(organizacionService.obtener(org.getId()));
    }

    @GetMapping("/mis-datos")
    public ResponseEntity<OrganizacionResumenDTO> misDatos() {
        return ResponseEntity.ok(organizacionService.resumenDeMiOrganizacion());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrganizacionDTO> crear(@Valid @RequestBody OrganizacionRequest request) {
        return ResponseEntity.ok(organizacionService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrganizacionDTO> actualizar(@PathVariable Long id,
                                                      @Valid @RequestBody OrganizacionRequest request) {
        return ResponseEntity.ok(organizacionService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        organizacionService.desactivar(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/resumen")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrganizacionResumenDTO> resumen(@PathVariable Long id) {
        return ResponseEntity.ok(organizacionService.resumen(id));
    }
}