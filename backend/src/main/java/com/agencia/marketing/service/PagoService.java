package com.agencia.marketing.service;

import com.agencia.marketing.dto.AbonoDTO;
import com.agencia.marketing.dto.PagoDTO;
import com.agencia.marketing.entity.Abono;
import com.agencia.marketing.entity.Cliente;
import com.agencia.marketing.entity.Pago;
import com.agencia.marketing.entity.Proyecto;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.AbonoRepository;
import com.agencia.marketing.repository.ClienteRepository;
import com.agencia.marketing.repository.PagoRepository;
import com.agencia.marketing.repository.ProyectoRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PagoService {

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private AbonoRepository abonoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    // ===== COBROS A CLIENTES =====
    @Transactional
    public PagoDTO crearCobroACliente(PagoDTO dto) {
        Pago pago = new Pago();
        pago.setTipoMovimiento(Pago.TipoMovimiento.COBRO_CLIENTE);
        pago.setMontoTotal(dto.getMontoTotal());
        pago.setMontoPagado(0.0);
        pago.setSaldoPendiente(dto.getMontoTotal());
        pago.setEstado(Pago.Estado.PENDIENTE);
        pago.setDescripcion(dto.getDescripcion());

        if (dto.getClienteId() != null) {
            Cliente cliente = clienteRepository.findById(dto.getClienteId())
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
            pago.setCliente(cliente);
        }

        if (dto.getProyectoId() != null) {
            Proyecto proyecto = proyectoRepository.findById(dto.getProyectoId())
                    .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
            pago.setProyecto(proyecto);
        }

        pago = pagoRepository.save(pago);
        auditoriaService.registrar("CREAR", "PAGO", pago.getId(), "Cobro a cliente: " + dto.getMontoTotal());
        return convertToDTO(pago);
    }

    // ===== PAGOS A EMPLEADOS =====
    @Transactional
    public PagoDTO crearPagoAEmpleado(PagoDTO dto) {
        Pago pago = new Pago();
        pago.setTipoMovimiento(Pago.TipoMovimiento.PAGO_EMPLEADO);
        pago.setMontoTotal(dto.getMontoTotal());
        pago.setMontoPagado(0.0);
        pago.setSaldoPendiente(dto.getMontoTotal());
        pago.setEstado(Pago.Estado.PENDIENTE);
        if (dto.getTipoPagoEmpleado() != null) {
            pago.setTipoPagoEmpleado(Pago.TipoPagoEmpleado.valueOf(dto.getTipoPagoEmpleado()));
        }
        pago.setDescripcion(dto.getDescripcion());

        if (dto.getEmpleadoId() != null) {
            Usuario empleado = usuarioRepository.findById(dto.getEmpleadoId())
                    .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
            pago.setEmpleado(empleado);
        }

        if (dto.getProyectoId() != null) {
            Proyecto proyecto = proyectoRepository.findById(dto.getProyectoId())
                    .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
            pago.setProyecto(proyecto);
        }

        pago = pagoRepository.save(pago);
        auditoriaService.registrar("CREAR", "PAGO", pago.getId(), "Pago a empleado: " + dto.getMontoTotal());
        return convertToDTO(pago);
    }

    // ===== ANTICIPOS A EMPLEADOS =====
    @Transactional
    public PagoDTO crearAnticipoAEmpleado(PagoDTO dto) {
        Pago pago = new Pago();
        pago.setTipoMovimiento(Pago.TipoMovimiento.ANTICIPO_EMPLEADO);
        pago.setMontoTotal(dto.getMontoTotal());
        pago.setMontoPagado(dto.getMontoTotal());
        pago.setSaldoPendiente(0.0);
        pago.setEstado(Pago.Estado.PAGADO);
        pago.setDescripcion("ANTICIPO: " + dto.getDescripcion());
        pago.setFechaUltimoAbono(LocalDate.now());

        if (dto.getEmpleadoId() != null) {
            Usuario empleado = usuarioRepository.findById(dto.getEmpleadoId())
                    .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
            pago.setEmpleado(empleado);
        }

        pago = pagoRepository.save(pago);
        auditoriaService.registrar("CREAR", "PAGO", pago.getId(), "Anticipo a empleado: " + dto.getMontoTotal());
        return convertToDTO(pago);
    }

    // ===== ABONOS =====
    @Transactional
    public PagoDTO registrarAbono(Long pagoId, AbonoDTO abonoDTO) {
        Pago pago = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado"));

        Abono abono = new Abono();
        abono.setPago(pago);
        abono.setMonto(abonoDTO.getMonto());
        abono.setFecha(abonoDTO.getFecha() != null ? abonoDTO.getFecha() : LocalDate.now());
        abono.setNotas(abonoDTO.getNotas());
        abono.setMetodoPago(abonoDTO.getMetodoPago() != null ? 
            Abono.MetodoPago.valueOf(abonoDTO.getMetodoPago()) : null);

        abonoRepository.save(abono);

        double nuevoPagado = pago.getMontoPagado() + abonoDTO.getMonto();
        pago.setMontoPagado(nuevoPagado);
        pago.setFechaUltimoAbono(abono.getFecha());

        if (nuevoPagado >= pago.getMontoTotal()) {
            pago.setEstado(Pago.Estado.PAGADO);
            pago.setSaldoPendiente(0.0);
        } else if (nuevoPagado > 0) {
            pago.setEstado(Pago.Estado.PARCIAL);
            pago.setSaldoPendiente(pago.getMontoTotal() - nuevoPagado);
        }

        pago = pagoRepository.save(pago);
        auditoriaService.registrar("ABONO", "PAGO", pago.getId(), "Abono: " + abonoDTO.getMonto());
        return convertToDTO(pago);
    }

    // ===== CONSULTAS =====
    public List<PagoDTO> getAllPagos() {
        return pagoRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public PagoDTO getPagoById(Long id) {
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado"));
        return convertToDTO(pago);
    }

    public List<PagoDTO> getPagosByCliente(Long clienteId) {
        return pagoRepository.findByClienteId(clienteId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<PagoDTO> getPagosByEmpleado(Long empleadoId) {
        return pagoRepository.findByEmpleadoId(empleadoId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<PagoDTO> getPagosByProyecto(Long proyectoId) {
        return pagoRepository.findByProyectoId(proyectoId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<PagoDTO> getPagosByEstado(String estado) {
        return pagoRepository.findByEstado(Pago.Estado.valueOf(estado)).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<PagoDTO> getCobrosAClientes() {
        return pagoRepository.findByTipoMovimiento(Pago.TipoMovimiento.COBRO_CLIENTE).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<PagoDTO> getPagosAEmpleados() {
        return pagoRepository.findByTipoMovimiento(Pago.TipoMovimiento.PAGO_EMPLEADO).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<PagoDTO> getAnticiposAEmpleados() {
        return pagoRepository.findByTipoMovimiento(Pago.TipoMovimiento.ANTICIPO_EMPLEADO).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deletePago(Long id) {
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado"));
        abonoRepository.deleteByPagoId(id);
        pagoRepository.delete(pago);
        auditoriaService.registrar("ELIMINAR", "PAGO", id, "Pago eliminado");
    }

    // ===== CONVERTIR DTO <-> ENTITY =====
    private PagoDTO convertToDTO(Pago pago) {
        return new PagoDTO(
                pago.getId(),
                pago.getTipoMovimiento() != null ? pago.getTipoMovimiento().name() : null,
                pago.getCliente() != null ? pago.getCliente().getId() : null,
                pago.getCliente() != null ? pago.getCliente().getNombreEmpresa() : null,
                pago.getEmpleado() != null ? pago.getEmpleado().getId() : null,
                pago.getEmpleado() != null ? pago.getEmpleado().getNombre() : null,
                pago.getProyecto() != null ? pago.getProyecto().getId() : null,
                pago.getProyecto() != null ? pago.getProyecto().getNombre() : null,
                pago.getMontoTotal(),
                pago.getMontoPagado(),
                pago.getSaldoPendiente(),
                pago.getEstado() != null ? pago.getEstado().name() : null,
                pago.getTipoPagoEmpleado() != null ? pago.getTipoPagoEmpleado().name() : null,
                pago.getDescripcion(),
                pago.getFechaCreacion(),
                pago.getFechaUltimoAbono()
        );
    }
}
