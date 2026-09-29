package com.agencia.marketing.controller;

import com.agencia.marketing.dto.RevisionContenidoDTO;
import com.agencia.marketing.service.RevisionContenidoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/calendario/revisiones")
public class RevisionContenidoController {

    @Autowired
    private RevisionContenidoService revisionContenidoService;

    @GetMapping("/pieza/{piezaId}")
    public ResponseEntity<List<RevisionContenidoDTO>> listarRevisiones(@PathVariable Long piezaId) {
        return ResponseEntity.ok(revisionContenidoService.listarRevisiones(piezaId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<RevisionContenidoDTO> crear(@Valid @RequestBody RevisionContenidoDTO dto) {
        return ResponseEntity.ok(revisionContenidoService.crearRevision(dto.getPiezaId(), dto.getEstado(), dto.getComentario()));
    }
}