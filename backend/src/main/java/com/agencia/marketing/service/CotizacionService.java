package com.agencia.marketing.service;

import com.agencia.marketing.dto.CotizacionDTO;
import com.agencia.marketing.dto.DetalleCotizacionDTO;
import com.agencia.marketing.entity.Cliente;
import com.agencia.marketing.entity.Contrato;
import com.agencia.marketing.entity.Cotizacion;
import com.agencia.marketing.entity.DetalleCotizacion;
import com.agencia.marketing.entity.Notificacion;
import com.agencia.marketing.entity.Prospecto;
import com.agencia.marketing.entity.Proyecto;
import com.agencia.marketing.entity.Servicio;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.ClienteRepository;
import com.agencia.marketing.repository.ContratoRepository;
import com.agencia.marketing.repository.CotizacionRepository;
import com.agencia.marketing.repository.DetalleCotizacionRepository;
import com.agencia.marketing.repository.ProspectoRepository;
import com.agencia.marketing.repository.ProyectoRepository;
import com.agencia.marketing.repository.ServicioRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CotizacionService {

    @Autowired
    private CotizacionRepository cotizacionRepository;

    @Autowired
    private DetalleCotizacionRepository detalleCotizacionRepository;

    @Autowired
    private ProspectoRepository prospectoRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ContratoRepository contratoRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private NotificacionService notificacionService;

    public List<CotizacionDTO> listar(String estado, Long proyectoId, Long clienteId) {
        List<Cotizacion> cotizaciones;
        if (proyectoId != null) {
            cotizaciones = cotizacionRepository.findByProyectoIdOrderByFechaEmisionDesc(proyectoId);
        } else if (clienteId != null) {
            cotizaciones = cotizacionRepository.findByClienteIdOrderByFechaEmisionDesc(clienteId);
        } else if (estado != null && !estado.isEmpty()) {
            try {
                Cotizacion.Estado est = Cotizacion.Estado.valueOf(estado);
                cotizaciones = cotizacionRepository.findByEstadoOrderByFechaEmisionDesc(est);
            } catch (Exception e) {
                cotizaciones = cotizacionRepository.findAll().stream()
                        .sorted((a, b) -> {
                            if (a.getFechaEmision() == null || b.getFechaEmision() == null) {
                                return 0;
                            }
                            return b.getFechaEmision().compareTo(a.getFechaEmision());
                        })
                        .collect(Collectors.toList());
            }
        } else {
            cotizaciones = cotizacionRepository.findAll().stream()
                    .sorted((a, b) -> {
                        if (a.getFechaEmision() == null || b.getFechaEmision() == null) {
                            return 0;
                        }
                        return b.getFechaEmision().compareTo(a.getFechaEmision());
                    })
                    .collect(Collectors.toList());
        }
        return cotizaciones.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public CotizacionDTO getById(Long id) {
        Cotizacion cotizacion = getEntityById(id);
        List<DetalleCotizacionDTO> items = detalleCotizacionRepository.findByCotizacionIdOrderByIdAsc(id).stream()
                .map(this::convertDetalleToDTO)
                .collect(Collectors.toList());
        CotizacionDTO dto = convertToDTO(cotizacion);
        dto.setItems(items);
        return dto;
    }

    @Transactional
    public CotizacionDTO crear(CotizacionDTO dto) {
        Cotizacion cotizacion = new Cotizacion();
        Proyecto proyecto = proyectoRepository.findById(dto.getProyectoId())
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        cotizacion.setProyecto(proyecto);
        cotizacion.setCliente(cliente);
        if (dto.getProspectoId() != null) {
            cotizacion.setProspecto(prospectoRepository.findById(dto.getProspectoId())
                    .orElseThrow(() -> new RuntimeException("Prospecto no encontrado")));
        }
        cotizacion.setNumero(generarNumero(dto.getClienteId()));
        cotizacion.setValidezDias(dto.getValidezDias() != null ? dto.getValidezDias() : 30);
        cotizacion.setEstado(Cotizacion.Estado.BORRADOR);
        cotizacion.setNotas(dto.getNotas());
        cotizacion.setCreadoPor(usuarioActual());
        cotizacion.setFechaEmision(LocalDate.now());

        List<DetalleCotizacion> items = new ArrayList<>();
        double total = 0.0;
        if (dto.getItems() != null) {
            for (DetalleCotizacionDTO itemDto : dto.getItems()) {
                DetalleCotizacion detalle = new DetalleCotizacion();
                if (itemDto.getServicioId() != null) {
                    detalle.setServicio(servicioRepository.findById(itemDto.getServicioId())
                            .orElseThrow(() -> new RuntimeException("Servicio no encontrado")));
                }
                detalle.setDescripcion(itemDto.getDescripcion());
                detalle.setCantidad(itemDto.getCantidad() != null ? itemDto.getCantidad() : 1);
                detalle.setPrecioUnitario(itemDto.getPrecioUnitario() != null ? itemDto.getPrecioUnitario() : 0.0);
                double linea = detalle.getPrecioUnitario() * detalle.getCantidad();
                detalle.setTotal(linea);
                detalle.setCotizacion(cotizacion);
                items.add(detalle);
                total += linea;
            }
        }
        cotizacion.setTotal(total);
        cotizacion = cotizacionRepository.save(cotizacion);
        for (DetalleCotizacion detalle : items) {
            detalleCotizacionRepository.save(detalle);
        }
        auditoriaService.registrar("CREAR_COTIZACION", "COTIZACION", cotizacion.getId(),
                "Cotización: " + cotizacion.getNumero() + " - Cliente: " + cliente.getNombreEmpresa());
        notificarUsuario(usuarioActual(), "Cotización creada",
                "Se creó la cotización " + cotizacion.getNumero(), "/cotizaciones/" + cotizacion.getId());
        return getById(cotizacion.getId());
    }

    @Transactional
    public CotizacionDTO actualizar(Long id, CotizacionDTO dto) {
        Cotizacion cotizacion = getEntityById(id);
        if (cotizacion.getEstado() != Cotizacion.Estado.BORRADOR
                && cotizacion.getEstado() != Cotizacion.Estado.ENVIADA) {
            throw new RuntimeException("Solo se puede editar una cotización en BORRADOR o ENVIADA");
        }
        if (dto.getValidezDias() != null) {
            cotizacion.setValidezDias(dto.getValidezDias());
        }
        if (dto.getNotas() != null) {
            cotizacion.setNotas(dto.getNotas());
        }
        if (dto.getProyectoId() != null) {
            cotizacion.setProyecto(proyectoRepository.findById(dto.getProyectoId())
                    .orElseThrow(() -> new RuntimeException("Proyecto no encontrado")));
        }
        if (dto.getClienteId() != null) {
            cotizacion.setCliente(clienteRepository.findById(dto.getClienteId())
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado")));
        }

        if (dto.getItems() != null) {
            detalleCotizacionRepository.deleteByCotizacionId(cotizacion.getId());
            List<DetalleCotizacion> items = new ArrayList<>();
            double total = 0.0;
            for (DetalleCotizacionDTO itemDto : dto.getItems()) {
                DetalleCotizacion detalle = new DetalleCotizacion();
                if (itemDto.getServicioId() != null) {
                    detalle.setServicio(servicioRepository.findById(itemDto.getServicioId())
                            .orElseThrow(() -> new RuntimeException("Servicio no encontrado")));
                }
                detalle.setDescripcion(itemDto.getDescripcion());
                detalle.setCantidad(itemDto.getCantidad() != null ? itemDto.getCantidad() : 1);
                detalle.setPrecioUnitario(itemDto.getPrecioUnitario() != null ? itemDto.getPrecioUnitario() : 0.0);
                double linea = detalle.getPrecioUnitario() * detalle.getCantidad();
                detalle.setTotal(linea);
                detalle.setCotizacion(cotizacion);
                items.add(detalle);
                total += linea;
            }
            cotizacion.setTotal(total);
            for (DetalleCotizacion detalle : items) {
                detalleCotizacionRepository.save(detalle);
            }
        }
        cotizacion = cotizacionRepository.save(cotizacion);
        auditoriaService.registrar("ACTUALIZAR_COTIZACION", "COTIZACION", id,
                "Cotización actualizada: " + cotizacion.getNumero());
        return getById(cotizacion.getId());
    }

    @Transactional
    public CotizacionDTO enviar(Long id) {
        Cotizacion cotizacion = getEntityById(id);
        if (cotizacion.getEstado() != Cotizacion.Estado.BORRADOR) {
            throw new RuntimeException("Solo se puede enviar una cotización en BORRADOR");
        }
        cotizacion.setEstado(Cotizacion.Estado.ENVIADA);
        cotizacion = cotizacionRepository.save(cotizacion);
        auditoriaService.registrar("ENVIAR_COTIZACION", "COTIZACION", id,
                "Cotización enviada: " + cotizacion.getNumero());
        notificarUsuario(usuarioActual(), "Cotización enviada",
                "La cotización " + cotizacion.getNumero() + " fue enviada al cliente",
                "/cotizaciones/" + cotizacion.getId());
        return getById(cotizacion.getId());
    }

    @Transactional
    public CotizacionDTO aceptar(Long id) {
        Cotizacion cotizacion = getEntityById(id);
        if (cotizacion.getEstado() != Cotizacion.Estado.ENVIADA) {
            throw new RuntimeException("Solo se puede aceptar una cotización ENVIADA");
        }
        cotizacion.setEstado(Cotizacion.Estado.ACEPTADA);
        cotizacion = cotizacionRepository.save(cotizacion);
        if (cotizacion.getProspecto() != null
                && cotizacion.getProspecto().getEstado() != Prospecto.Estado.GANADO) {
            Prospecto prospecto = cotizacion.getProspecto();
            prospecto.setEstado(Prospecto.Estado.GANADO);
            prospectoRepository.save(prospecto);
            auditoriaService.registrar("ACTUALIZAR_PROSPECTO", "PROSPECTO", prospecto.getId(),
                    "Prospecto GANADO por cotización aceptada: " + cotizacion.getNumero());
        }
        auditoriaService.registrar("ACEPTAR_COTIZACION", "COTIZACION", id,
                "Cotización aceptada: " + cotizacion.getNumero());
        notificarUsuario(usuarioActual(), "Cotización aceptada",
                "La cotización " + cotizacion.getNumero() + " fue aceptada",
                "/cotizaciones/" + cotizacion.getId());
        return getById(cotizacion.getId());
    }

    @Transactional
    public CotizacionDTO rechazar(Long id) {
        Cotizacion cotizacion = getEntityById(id);
        if (cotizacion.getEstado() != Cotizacion.Estado.ENVIADA) {
            throw new RuntimeException("Solo se puede rechazar una cotización ENVIADA");
        }
        cotizacion.setEstado(Cotizacion.Estado.RECHAZADA);
        cotizacion = cotizacionRepository.save(cotizacion);
        if (cotizacion.getProspecto() != null
                && cotizacion.getProspecto().getEstado() != Prospecto.Estado.PERDIDO
                && cotizacion.getProspecto().getEstado() != Prospecto.Estado.INACTIVO) {
            Prospecto prospecto = cotizacion.getProspecto();
            prospecto.setEstado(Prospecto.Estado.PERDIDO);
            prospectoRepository.save(prospecto);
            auditoriaService.registrar("ACTUALIZAR_PROSPECTO", "PROSPECTO", prospecto.getId(),
                    "Prospecto PERDIDO por cotización rechazada: " + cotizacion.getNumero());
        }
        auditoriaService.registrar("RECHAZAR_COTIZACION", "COTIZACION", id,
                "Cotización rechazada: " + cotizacion.getNumero());
        notificarUsuario(usuarioActual(), "Cotización rechazada",
                "La cotización " + cotizacion.getNumero() + " fue rechazada",
                "/cotizaciones/" + cotizacion.getId());
        return getById(cotizacion.getId());
    }

    @Transactional
    public int marcarVencidas() {
        List<Cotizacion> enviadas = cotizacionRepository.findByEstadoOrderByFechaEmisionDesc(Cotizacion.Estado.ENVIADA);
        int contador = 0;
        LocalDate hoy = LocalDate.now();
        for (Cotizacion c : enviadas) {
            LocalDate vencimiento = c.getFechaEmision().plusDays(c.getValidezDias() != null ? c.getValidezDias() : 30);
            if (vencimiento.isBefore(hoy)) {
                c.setEstado(Cotizacion.Estado.VENCIDA);
                cotizacionRepository.save(c);
                auditoriaService.registrar("VENCER_COTIZACION", "COTIZACION", c.getId(),
                        "Cotización vencida: " + c.getNumero());
                contador++;
            }
        }
        return contador;
    }

    @Transactional
    public CotizacionDTO cancelar(Long id) {
        Cotizacion cotizacion = getEntityById(id);
        if (cotizacion.getEstado() == Cotizacion.Estado.ACEPTADA
                || cotizacion.getEstado() == Cotizacion.Estado.CANCELADA
                || cotizacion.getEstado() == Cotizacion.Estado.VENCIDA) {
            throw new RuntimeException("La cotización no se puede cancelar en su estado actual");
        }
        cotizacion.setEstado(Cotizacion.Estado.CANCELADA);
        cotizacion = cotizacionRepository.save(cotizacion);
        auditoriaService.registrar("CANCELAR_COTIZACION", "COTIZACION", id,
                "Cotización cancelada: " + cotizacion.getNumero());
        notificarUsuario(usuarioActual(), "Cotización cancelada",
                "La cotización " + cotizacion.getNumero() + " fue cancelada",
                "/cotizaciones/" + cotizacion.getId());
        return getById(cotizacion.getId());
    }

    @Transactional
    public CotizacionDTO duplicar(Long id) {
        Cotizacion original = getEntityById(id);
        Cotizacion copia = new Cotizacion();
        copia.setProyecto(original.getProyecto());
        copia.setCliente(original.getCliente());
        copia.setProspecto(original.getProspecto());
        copia.setNumero(generarNumero(original.getCliente().getId()));
        copia.setValidezDias(original.getValidezDias());
        copia.setEstado(Cotizacion.Estado.BORRADOR);
        copia.setNotas(original.getNotas());
        copia.setCreadoPor(usuarioActual());
        copia.setFechaEmision(LocalDate.now());

        List<DetalleCotizacion> items = detalleCotizacionRepository.findByCotizacionIdOrderByIdAsc(id);
        List<DetalleCotizacion> copiasItems = new ArrayList<>();
        double total = 0.0;
        for (DetalleCotizacion item : items) {
            DetalleCotizacion detalle = new DetalleCotizacion();
            detalle.setServicio(item.getServicio());
            detalle.setDescripcion(item.getDescripcion());
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(item.getPrecioUnitario());
            detalle.setTotal(item.getPrecioUnitario() * item.getCantidad());
            detalle.setCotizacion(copia);
            copiasItems.add(detalle);
            total += detalle.getTotal();
        }
        copia.setTotal(total);
        copia = cotizacionRepository.save(copia);
        for (DetalleCotizacion detalle : copiasItems) {
            detalleCotizacionRepository.save(detalle);
        }
        auditoriaService.registrar("DUPLICAR_COTIZACION", "COTIZACION", copia.getId(),
                "Cotización " + copia.getNumero() + " duplicada desde " + original.getNumero());
        notificarUsuario(usuarioActual(), "Cotización duplicada",
                "Se creó la cotización " + copia.getNumero() + " a partir de " + original.getNumero(),
                "/cotizaciones/" + copia.getId());
        return getById(copia.getId());
    }

    @Transactional
    public void eliminar(Long id) {
        Cotizacion cotizacion = getEntityById(id);
        if (cotizacion.getEstado() != Cotizacion.Estado.BORRADOR
                && cotizacion.getEstado() != Cotizacion.Estado.RECHAZADA
                && cotizacion.getEstado() != Cotizacion.Estado.VENCIDA
                && cotizacion.getEstado() != Cotizacion.Estado.CANCELADA) {
            throw new RuntimeException("Solo se puede eliminar una cotización en BORRADOR, RECHAZADA, VENCIDA o CANCELADA");
        }
        String numero = cotizacion.getNumero();
        detalleCotizacionRepository.deleteByCotizacionId(id);
        cotizacionRepository.delete(cotizacion);
        auditoriaService.registrar("ELIMINAR_COTIZACION", "COTIZACION", id, "Cotización: " + numero);
    }

    @Transactional
    public Contrato convertirEnContrato(Long id) {
        Cotizacion cotizacion = getEntityById(id);
        if (cotizacion.getEstado() != Cotizacion.Estado.ACEPTADA) {
            throw new RuntimeException("Solo se puede convertir en contrato una cotización ACEPTADA");
        }
        Contrato contrato = new Contrato();
        contrato.setProyecto(cotizacion.getProyecto());
        contrato.setCliente(cotizacion.getCliente());
        contrato.setCotizacion(cotizacion);
        contrato.setNumero(generarNumeroContrato());
        contrato.setMonto(cotizacion.getTotal());
        contrato.setFechaInicio(LocalDate.now());
        contrato.setFechaFin(LocalDate.now().plusYears(1));
        contrato.setEstado(Contrato.Estado.ACTIVO);
        contrato.setCondiciones(cotizacion.getNotas());
        contrato = contratoRepository.save(contrato);
        auditoriaService.registrar("CREAR_CONTRATO_DESDE_COTIZACION", "CONTRATO", contrato.getId(),
                "Contrato " + contrato.getNumero() + " generado desde la cotización " + cotizacion.getNumero());
        notificarUsuario(usuarioActual(), "Contrato generado",
                "Se generó el contrato " + contrato.getNumero() + " desde la cotización " + cotizacion.getNumero(),
                "/contratos/" + contrato.getId());
        return contrato;
    }

    public Cotizacion getEntityById(Long id) {
        return cotizacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada"));
    }

    private String generarNumero(Long clienteId) {
        String base = "COT-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        long secuencia = cotizacionRepository.countByClienteId(clienteId) + 1;
        String numero = base + secuencia;
        while (cotizacionRepository.existsByNumero(numero)) {
            secuencia++;
            numero = base + secuencia;
        }
        return numero;
    }

    private String generarNumeroContrato() {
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

    private CotizacionDTO convertToDTO(Cotizacion cotizacion) {
        if (cotizacion == null) {
            return null;
        }
        CotizacionDTO dto = new CotizacionDTO();
        dto.setId(cotizacion.getId());
        if (cotizacion.getProyecto() != null) {
            dto.setProyectoId(cotizacion.getProyecto().getId());
            dto.setProyectoNombre(cotizacion.getProyecto().getNombre());
        }
        if (cotizacion.getCliente() != null) {
            dto.setClienteId(cotizacion.getCliente().getId());
            dto.setClienteNombre(cotizacion.getCliente().getNombreEmpresa());
        }
        if (cotizacion.getProspecto() != null) {
            dto.setProspectoId(cotizacion.getProspecto().getId());
        }
        dto.setNumero(cotizacion.getNumero());
        dto.setTotal(cotizacion.getTotal());
        dto.setValidezDias(cotizacion.getValidezDias());
        dto.setEstado(cotizacion.getEstado());
        dto.setNotas(cotizacion.getNotas());
        if (cotizacion.getCreadoPor() != null) {
            dto.setCreadoPorId(cotizacion.getCreadoPor().getId());
            dto.setCreadoPorNombre(cotizacion.getCreadoPor().getNombre());
        }
        dto.setFechaEmision(cotizacion.getFechaEmision());
        LocalDate vencimiento = cotizacion.getFechaEmision()
                .plusDays(cotizacion.getValidezDias() != null ? cotizacion.getValidezDias() : 30);
        dto.setFechaVencimiento(vencimiento);
        dto.setFechaCreacion(cotizacion.getFechaCreacion());
        dto.setEstadoDetalle(calcularEstadoDetalle(cotizacion, vencimiento));
        return dto;
    }

    private String calcularEstadoDetalle(Cotizacion cotizacion, LocalDate vencimiento) {
        if (cotizacion.getEstado() == Cotizacion.Estado.BORRADOR) {
            return "EN_EDICION";
        }
        if (cotizacion.getEstado() == Cotizacion.Estado.ENVIADA && vencimiento.isBefore(LocalDate.now())) {
            return "VENCIDA";
        }
        if (cotizacion.getEstado() == Cotizacion.Estado.ACEPTADA) {
            return "GANADA";
        }
        if (cotizacion.getEstado() == Cotizacion.Estado.RECHAZADA) {
            return "PERDIDA";
        }
        if (cotizacion.getEstado() == Cotizacion.Estado.CANCELADA) {
            return "CANCELADA";
        }
        return cotizacion.getEstado().name();
    }

    private DetalleCotizacionDTO convertDetalleToDTO(DetalleCotizacion detalle) {
        DetalleCotizacionDTO dto = new DetalleCotizacionDTO();
        dto.setId(detalle.getId());
        if (detalle.getCotizacion() != null) {
            dto.setCotizacionId(detalle.getCotizacion().getId());
        }
        if (detalle.getServicio() != null) {
            dto.setServicioId(detalle.getServicio().getId());
            dto.setServicioNombre(detalle.getServicio().getNombre());
        }
        dto.setDescripcion(detalle.getDescripcion());
        dto.setCantidad(detalle.getCantidad());
        dto.setPrecioUnitario(detalle.getPrecioUnitario());
        dto.setTotal(detalle.getTotal());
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