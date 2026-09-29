package com.agencia.marketing.controller;

import com.agencia.marketing.dto.PiezaContenidoDTO;
import com.agencia.marketing.service.PiezaContenidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/calendario/piezas")
public class PiezaContenidoController {

    @Autowired
    private PiezaContenidoService piezaContenidoService;

    @GetMapping("/publicacion/{publicacionId}")
    public ResponseEntity<List<PiezaContenidoDTO>> listarPorPublicacion(@PathVariable Long publicacionId) {
        return ResponseEntity.ok(piezaContenidoService.listarPorPublicacion(publicacionId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<PiezaContenidoDTO> subir(
            @RequestParam("publicacionId") Long publicacionId,
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(value = "descripcion", required = false) String descripcion) {
        return ResponseEntity.ok(piezaContenidoService.subirPieza(publicacionId, archivo, descripcion));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        piezaContenidoService.eliminarPieza(id);
        return ResponseEntity.ok().build();
    }
}