package com.agencia.marketing.service;

import com.agencia.marketing.dto.ContratoDTO;
import com.agencia.marketing.entity.Cliente;
import com.agencia.marketing.entity.Contrato;
import com.agencia.marketing.entity.Cotizacion;
import com.agencia.marketing.entity.Notificacion;
import com.agencia.marketing.entity.Proyecto;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.ClienteRepository;
import com.agencia.marketing.repository.ContratoRepository;
import com.agencia.marketing.repository.CotizacionRepository;
import com.agencia.marketing.repository.ProyectoRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContratoService {

    @Autowired
    private ContratoRepository contratoRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CotizacionRepository cotizacionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private NotificacionService notificacionService;

    public List<ContratoDTO> listar(String estado, Long proyectoId, Long clienteId) {
        List<Contrato> contratos;
        if (proyectoId != null) {
            contratos = contratoRepository.findByProyectoIdOrderByIdDesc(proyectoId);
        } else if (clienteId != null) {
            contratos = contratoRepository.findByClienteIdOrderByIdDesc(clienteId);
        } else if (estado != null && !estado.isEmpty()) {
            try {
                Contrato.Estado est = Contrato.Estado.valueOf(estado);
                contratos = contratoRepository.findByEstadoOrderByIdDesc(est);
            } catch (Exception e) {
                contratos = contratoRepository.findAll();
            }
        } else {
            contratos = contratoRepository.findAll();
        }
        return contratos.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public ContratoDTO getById(Long id) {
        return convertToDTO(getEntityById(id));
    }

    @Transactional
    public ContratoDTO crear(ContratoDTO dto) {
        Proyecto proyecto = proyectoRepository.findById(dto.getProyectoId())
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        if (dto.getFechaInicio() == null) {
            throw new RuntimeException("La fecha de inicio es obligatoria");
        }
        if (dto.getFechaFin() == null) {
            throw new RuntimeException("La fecha de fin es obligatoria");
        }
        if (dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new RuntimeException("La fecha de fin no puede ser anterior a la fecha de inicio");
        }
        Contrato contrato = new Contrato();
        contrato.setProyecto(proyecto);
        contrato.setCliente(cliente);
        if (dto.getCotizacionId() != null) {
            contrato.setCotizacion(cotizacionRepository.findById(dto.getCotizacionId())
                    .orElseThrow(() -> new RuntimeException("Cotización no encontrada")));
        }
        contrato.setNumero(generarNumero());
        contrato.setMonto(dto.getMonto() != null ? dto.getMonto() : 0.0);
        contrato.setFechaInicio(dto.getFechaInicio());
        contrato.setFechaFin(dto.getFechaFin());
        contrato.setEstado(Contrato.Estado.BORRADOR);
        contrato.setCondiciones(dto.getCondiciones());
        contrato = contratoRepository.save(contrato);
        auditoriaService.registrar("CREAR_CONTRATO", "CONTRATO", contrato.getId(),
                "Contrato: " + contrato.getNumero() + " - Cliente: " + cliente.getNombreEmpresa());
        notificarUsuario(usuarioActual(), "Contrato creado",
                "Se creó el contrato " + contrato.getNumero(), "/contratos/" + contrato.getId());
        return convertToDTO(contrato);
    }

    @Transactional
    public ContratoDTO actualizar(Long id, ContratoDTO dto) {
        Contrato contrato = getEntityById(id);
        if (contrato.getEstado() != Contrato.Estado.BORRADOR) {
            throw new RuntimeException("Solo se puede editar un contrato en BORRADOR");
        }
        if (dto.getProyectoId() != null) {
            contrato.setProyecto(proyectoRepository.findById(dto.getProyectoId())
                    .orElseThrow(() -> new RuntimeException("Proyecto no encontrado")));
        }
        if (dto.getClienteId() != null) {
            contrato.setCliente(clienteRepository.findById(dto.getClienteId())
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado")));
        }
        if (dto.getCotizacionId() != null) {
            contrato.setCotizacion(cotizacionRepository.findById(dto.getCotizacionId())
                    .orElseThrow(() -> new RuntimeException("Cotización no encontrada")));
        }
        if (dto.getMonto() != null) {
            contrato.setMonto(dto.getMonto());
        }
        if (dto.getFechaInicio() != null) {
            contrato.setFechaInicio(dto.getFechaInicio());
        }
        if (dto.getFechaFin() != null) {
            if (dto.getFechaFin().isBefore(contrato.getFechaInicio())) {
                throw new RuntimeException("La fecha de fin no puede ser anterior a la fecha de inicio");
            }
            contrato.setFechaFin(dto.getFechaFin());
        }
        if (dto.getCondiciones() != null) {
            contrato.setCondiciones(dto.getCondiciones());
        }
        contrato = contratoRepository.save(contrato);
        auditoriaService.registrar("ACTUALIZAR_CONTRATO", "CONTRATO", id,
                "Contrato actualizado: " + contrato.getNumero());
        return convertToDTO(contrato);
    }

    @Transactional
    public ContratoDTO activar(Long id) {
        Contrato contrato = getEntityById(id);
        if (contrato.getEstado() != Contrato.Estado.BORRADOR) {
            throw new RuntimeException("Solo se puede activar un contrato en BORRADOR");
        }
        contrato.setEstado(Contrato.Estado.ACTIVO);
        contrato = contratoRepository.save(contrato);
        auditoriaService.registrar("ACTIVAR_CONTRATO", "CONTRATO", id,
                "Contrato activado: " + contrato.getNumero());
        notificarUsuario(usuarioActual(), "Contrato activado",
                "El contrato " + contrato.getNumero() + " fue activado",
                "/contratos/" + contrato.getId());
        return convertToDTO(contrato);
    }

    @Transactional
    public ContratoDTO completar(Long id) {
        Contrato contrato = getEntityById(id);
        if (contrato.getEstado() != Contrato.Estado.ACTIVO) {
            throw new RuntimeException("Solo se puede completar un contrato ACTIVO");
        }
        contrato.setEstado(Contrato.Estado.COMPLETADO);
        contrato = contratoRepository.save(contrato);
        auditoriaService.registrar("COMPLETAR_CONTRATO", "CONTRATO", id,
                "Contrato completado: " + contrato.getNumero());
        notificarUsuario(usuarioActual(), "Contrato completado",
                "El contrato " + contrato.getNumero() + " fue completado",
                "/contratos/" + contrato.getId());
        return convertToDTO(contrato);
    }

    @Transactional
    public ContratoDTO cancelar(Long id) {
        Contrato contrato = getEntityById(id);
        if (contrato.getEstado() != Contrato.Estado.BORRADOR
                && contrato.getEstado() != Contrato.Estado.ACTIVO) {
            throw new RuntimeException("Solo se puede cancelar un contrato en BORRADOR o ACTIVO");
        }
        contrato.setEstado(Contrato.Estado.CANCELADO);
        contrato = contratoRepository.save(contrato);
        auditoriaService.registrar("CANCELAR_CONTRATO", "CONTRATO", id,
                "Contrato cancelado: " + contrato.getNumero());
        notificarUsuario(usuarioActual(), "Contrato cancelado",
                "El contrato " + contrato.getNumero() + " fue cancelado",
                "/contratos/" + contrato.getId());
        return convertToDTO(contrato);
    }

    @Transactional
    public ContratoDTO firmar(Long id, LocalDate fechaFirma) {
        Contrato contrato = getEntityById(id);
        if (contrato.getEstado() != Contrato.Estado.ACTIVO
                && contrato.getEstado() != Contrato.Estado.BORRADOR) {
            throw new RuntimeException("Solo se puede firmar un contrato en BORRADOR o ACTIVO");
        }
        contrato.setFirmadoPor(usuarioActual());
        contrato.setFechaFirma(fechaFirma != null ? fechaFirma : LocalDate.now());
        contrato = contratoRepository.save(contrato);
        auditoriaService.registrar("FIRMAR_CONTRATO", "CONTRATO", id,
                "Contrato firmado: " + contrato.getNumero());
        notificarUsuario(usuarioActual(), "Contrato firmado",
                "El contrato " + contrato.getNumero() + " fue firmado",
                "/contratos/" + contrato.getId());
        return convertToDTO(contrato);
    }

    @Transactional
    public void eliminar(Long id) {
        Contrato contrato = getEntityById(id);
        if (contrato.getEstado() != Contrato.Estado.BORRADOR
                && contrato.getEstado() != Contrato.Estado.CANCELADO) {
            throw new RuntimeException("Solo se puede eliminar un contrato en BORRADOR o CANCELADO");
        }
        String numero = contrato.getNumero();
        contratoRepository.delete(contrato);
        auditoriaService.registrar("ELIMINAR_CONTRATO", "CONTRATO", id, "Contrato: " + numero);
    }

    public Contrato getEntityById(Long id) {
        return contratoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contrato no encontrado"));
    }

    private String generarNumero() {
        String base = "CT-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        long secuencia = contratoRepository.count() + 1;
        String numero = base + secuencia;
        while (contratoRepository.existsByNumero(numero)) {
            secuencia++;
            numero = base + secuencia;
        }
        return numero;
    }

    private void notificarUsuario(Usuario usuario, String titulo, String mensaje, String referencia) {
        try {
            if (usuario != null) {
                notificacionService.crear(usuario, Notificacion.Tipo.SISTEMA, titulo, mensaje, referencia);
            }
        } catch (Exception ignored) {
        }
    }

    private ContratoDTO convertToDTO(Contrato contrato) {
        if (contrato == null) {
            return null;
        }
        ContratoDTO dto = new ContratoDTO();
        dto.setId(contrato.getId());
        if (contrato.getProyecto() != null) {
            dto.setProyectoId(contrato.getProyecto().getId());
            dto.setProyectoNombre(contrato.getProyecto().getNombre());
        }
        if (contrato.getCliente() != null) {
            dto.setClienteId(contrato.getCliente().getId());
            dto.setClienteNombre(contrato.getCliente().getNombreEmpresa());
        }
        if (contrato.getCotizacion() != null) {
            dto.setCotizacionId(contrato.getCotizacion().getId());
        }
        dto.setNumero(contrato.getNumero());
        dto.setMonto(contrato.getMonto());
        dto.setFechaInicio(contrato.getFechaInicio());
        dto.setFechaFin(contrato.getFechaFin());
        dto.setEstado(contrato.getEstado());
        dto.setCondiciones(contrato.getCondiciones());
        if (contrato.getFirmadoPor() != null) {
            dto.setFirmadoPorId(contrato.getFirmadoPor().getId());
            dto.setFirmadoPorNombre(contrato.getFirmadoPor().getNombre());
        }
        dto.setFechaFirma(contrato.getFechaFirma());
        dto.setFechaCreacion(contrato.getFechaCreacion());
        return dto;
    }

    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserDetails userDetails) {
            return usuarioRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return null;
    }
}