package com.agencia.marketing.controller;

import com.agencia.marketing.dto.EntregableDTO;
import com.agencia.marketing.dto.RevisionEntregableDTO;
import com.agencia.marketing.entity.RevisionEntregable;
import com.agencia.marketing.service.EntregableService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/entregables")
public class EntregableController {

    @Autowired
    private EntregableService entregableService;

    @GetMapping("/tarea/{tareaId}")
    public ResponseEntity<List<EntregableDTO>> getByTarea(@PathVariable Long tareaId) {
        return ResponseEntity.ok(entregableService.getEntregablesByTarea(tareaId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntregableDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(entregableService.getEntregableById(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EntregableDTO> subir(
            @RequestParam("tareaId") Long tareaId,
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(value = "comentario", required = false) String comentario) {
        return ResponseEntity.ok(entregableService.subirEntregable(tareaId, archivo, comentario));
    }

    @PostMapping(value = "/{id}/version", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EntregableDTO> agregarVersion(
            @PathVariable Long id,
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(value = "comentario", required = false) String comentario) {
        return ResponseEntity.ok(entregableService.agregarVersion(id, archivo, comentario));
    }

    @PostMapping("/{id}/revision")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<EntregableDTO> revisar(
            @PathVariable Long id,
            @Valid @RequestBody RevisionEntregableDTO dto) {
        return ResponseEntity.ok(entregableService.revisar(id, dto.getAccionEnum(), dto.getComentario()));
    }

    @GetMapping("/{id}/descargar")
    public ResponseEntity<Resource> descargar(
            @PathVariable Long id,
            @RequestParam(value = "version", required = false) Integer version) {
        Resource resource = entregableService.descargar(id, version);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        entregableService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}