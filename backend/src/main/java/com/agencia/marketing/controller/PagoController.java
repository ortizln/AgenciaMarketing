package com.agencia.marketing.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.agencia.marketing.dto.AbonoDTO;
import com.agencia.marketing.dto.PagoDTO;
import com.agencia.marketing.service.PagoService;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    @Autowired
    private PagoService pagoService;

    // ===== CONSULTAS GENERALES =====
    @GetMapping
    public ResponseEntity<List<PagoDTO>> getAllPagos() {
        return ResponseEntity.ok(pagoService.getAllPagos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagoDTO> getPagoById(@PathVariable Long id) {
        return ResponseEntity.ok(pagoService.getPagoById(id));
    }

    // ===== COBROS A CLIENTES =====
    @PostMapping("/cobro-cliente")
    public ResponseEntity<PagoDTO> crearCobroACliente(@Valid @RequestBody PagoDTO dto) {
        return ResponseEntity.ok(pagoService.crearCobroACliente(dto));
    }

    @GetMapping("/cobros-clientes")
    public ResponseEntity<List<PagoDTO>> getCobrosAClientes() {
        return ResponseEntity.ok(pagoService.getCobrosAClientes());
    }

    // ===== PAGOS A EMPLEADOS =====
    @PostMapping("/pago-empleado")
    public ResponseEntity<PagoDTO> crearPagoAEmpleado(@Valid @RequestBody PagoDTO dto) {
        return ResponseEntity.ok(pagoService.crearPagoAEmpleado(dto));
    }

    @GetMapping("/pagos-empleados")
    public ResponseEntity<List<PagoDTO>> getPagosAEmpleados() {
        return ResponseEntity.ok(pagoService.getPagosAEmpleados());
    }

    @GetMapping("/empleado/{empleadoId}")
    public ResponseEntity<List<PagoDTO>> getPagosByEmpleado(@PathVariable Long empleadoId) {
        return ResponseEntity.ok(pagoService.getPagosByEmpleado(empleadoId));
    }

    // ===== ANTICIPOS =====
    @PostMapping("/anticipo-empleado")
    public ResponseEntity<PagoDTO> crearAnticipoAEmpleado(@Valid @RequestBody PagoDTO dto) {
        return ResponseEntity.ok(pagoService.crearAnticipoAEmpleado(dto));
    }

    @GetMapping("/anticipos")
    public ResponseEntity<List<PagoDTO>> getAnticiposAEmpleados() {
        return ResponseEntity.ok(pagoService.getAnticiposAEmpleados());
    }

    // ===== ABONOS =====
    @PostMapping("/{pagoId}/abonos")
    public ResponseEntity<PagoDTO> registrarAbono(@PathVariable Long pagoId, @Valid @RequestBody AbonoDTO abonoDTO) {
        return ResponseEntity.ok(pagoService.registrarAbono(pagoId, abonoDTO));
    }

    // ===== FILTRAR POR PROYECTO =====
    @GetMapping("/proyecto/{proyectoId}")
    public ResponseEntity<List<PagoDTO>> getPagosByProyecto(@PathVariable Long proyectoId) {
        return ResponseEntity.ok(pagoService.getPagosByProyecto(proyectoId));
    }

    // ===== FILTRAR POR ESTADO =====
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<PagoDTO>> getPagosByEstado(@PathVariable String estado) {
        return ResponseEntity.ok(pagoService.getPagosByEstado(estado));
    }

    // ===== ELIMINAR =====
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePago(@PathVariable Long id) {
        pagoService.deletePago(id);
        return ResponseEntity.ok().build();
    }
}
