package com.agencia.marketing.controller;

import com.agencia.marketing.dto.ClienteDTO;
import com.agencia.marketing.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @GetMapping
    public ResponseEntity<List<ClienteDTO>> getAllClientes() {
        return ResponseEntity.ok(clienteService.getAllClientes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteDTO> getClienteById(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.getClienteById(id));
    }

    @PostMapping
    public ResponseEntity<ClienteDTO> createCliente(@Valid @RequestBody ClienteDTO clienteDTO) {
        return ResponseEntity.ok(clienteService.createCliente(clienteDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteDTO> updateCliente(@PathVariable Long id, @Valid @RequestBody ClienteDTO clienteDTO) {
        return ResponseEntity.ok(clienteService.updateCliente(id, clienteDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCliente(@PathVariable Long id) {
        clienteService.deleteCliente(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/proyectos")
    public ResponseEntity<List<com.agencia.marketing.dto.ProyectoDTO>> getProyectosByCliente(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.getClienteEntityById(id).getProyectos().stream()
                .map(p -> new com.agencia.marketing.dto.ProyectoDTO(
                        p.getId(), p.getNombre(), p.getDescripcion(), p.getFechaInicio(),
                        p.getFechaFin(), p.getEstado(), p.getPorcentajeAvance(),
                        p.getCliente().getId(), p.getCliente().getNombreEmpresa(),
                        p.getManager().getId(), p.getManager().getNombre()
                ))
                .collect(java.util.stream.Collectors.toList()));
    }
}
