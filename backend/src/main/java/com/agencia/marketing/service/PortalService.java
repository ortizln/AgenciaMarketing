package com.agencia.marketing.service;

import com.agencia.marketing.dto.PortalCalendarioDTO;
import com.agencia.marketing.dto.PortalEntregableDTO;
import com.agencia.marketing.dto.PortalPagoDTO;
import com.agencia.marketing.dto.PortalProyectoDTO;
import com.agencia.marketing.dto.PortalResumenDTO;
import com.agencia.marketing.dto.PortalRevisionDTO;
import com.agencia.marketing.entity.CalendarioPublicacion;
import com.agencia.marketing.entity.Cliente;
import com.agencia.marketing.entity.Entregable;
import com.agencia.marketing.entity.Notificacion;
import com.agencia.marketing.entity.Pago;
import com.agencia.marketing.entity.Proyecto;
import com.agencia.marketing.entity.RevisionEntregable;
import com.agencia.marketing.entity.Tarea;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.CalendarioPublicacionRepository;
import com.agencia.marketing.repository.ClienteRepository;
import com.agencia.marketing.repository.EntregableRepository;
import com.agencia.marketing.repository.GastoRepository;
import com.agencia.marketing.repository.PagoRepository;
import com.agencia.marketing.repository.ProyectoRepository;
import com.agencia.marketing.repository.TareaRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PortalService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private TareaRepository tareaRepository;

    @Autowired
    private EntregableRepository entregableRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private GastoRepository gastoRepository;

    @Autowired
    private CalendarioPublicacionRepository calendarioPublicacionRepository;

    @Autowired
    private GastoService gastoService;

    @Autowired
    private NotificacionService notificacionService;

    @Autowired
    private AuditoriaService auditoriaService;

    // ===== RESUMEN =====
    @Transactional(readOnly = true)
    public PortalResumenDTO resumen(Long clienteIdParam) {
        Long clienteId = resolverClienteId(clienteIdParam);
        if (clienteId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Debe especificar ?clienteId= para ver el resumen del portal");
        }
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cliente no encontrado"));

        List<Proyecto> proyectos = proyectoRepository.findByClienteId(clienteId);
        int proyectosTotal = proyectos.size();
        int proyectosActivos = (int) proyectos.stream()
                .filter(p -> p.getEstado() == Proyecto.Estado.EN_PROGRESO)
                .count();

        long tareasPendientes = tareaRepository.countByClienteIdAndEstadoIn(clienteId,
                List.of(Tarea.Estado.PENDIENTE, Tarea.Estado.EN_PROCESO));

        long entregablesEnRevision = entregableRepository.findByClienteId(clienteId).stream()
                .filter(e -> e.getEstado() == Entregable.Estado.EN_REVISION
                        || e.getEstado() == Entregable.Estado.CAMBIOS_SOLICITADOS)
                .count();

        double porCobrar = 0.0;
        double recibidos = 0.0;
        for (Pago pago : pagoRepository.findByClienteId(clienteId)) {
            if (pago.getTipoMovimiento() != Pago.TipoMovimiento.COBRO_CLIENTE) {
                continue;
            }
            recibidos += pago.getMontoPagado() != null ? pago.getMontoPagado() : 0.0;
            if (pago.getEstado() != Pago.Estado.PAGADO && pago.getEstado() != Pago.Estado.CANCELADO) {
                porCobrar += pago.getSaldoPendiente() != null ? pago.getSaldoPendiente() : 0.0;
            }
        }

        double gastos = redondear(gastoRepository.totalGastosPorCliente(clienteId));
        double saldo = redondear(recibidos - gastos);

        return new PortalResumenDTO(clienteId, cliente.getNombreEmpresa(), proyectosActivos, proyectosTotal,
                (int) tareasPendientes, (int) entregablesEnRevision,
                redondear(porCobrar), redondear(recibidos), gastos, saldo);
    }

    // ===== PROYECTOS =====
    @Transactional(readOnly = true)
    public List<PortalProyectoDTO> proyectos(Long clienteIdParam) {
        Long clienteId = resolverClienteId(clienteIdParam);
        List<Proyecto> proyectos = (clienteId != null) ? proyectoRepository.findByClienteId(clienteId)
                : proyectoRepository.findAll();
        return proyectos.stream().map(this::convertProyecto).collect(Collectors.toList());
    }

    private PortalProyectoDTO convertProyecto(Proyecto p) {
        List<Tarea> tareas = tareaRepository.findByProyectoId(p.getId());
        long total = tareas.size();
        long completadas = tareas.stream().filter(t -> t.getEstado() == Tarea.Estado.APROBADO).count();
        Map<String, Object> finanzas = gastoService.resumenFinancieroProyecto(p.getId());
        return new PortalProyectoDTO(p.getId(), p.getNombre(),
                p.getEstado() != null ? p.getEstado().name() : null,
                p.getFechaInicio(), p.getFechaFin(), p.getPorcentajeAvance(), p.getValorProyecto(),
                total, completadas,
                (Double) finanzas.get("ingresoTotal"),
                (Double) finanzas.get("costoTotal"),
                (Double) finanzas.get("rentabilidad"));
    }

    // ===== ENTREGABLES =====
    @Transactional(readOnly = true)
    public List<PortalEntregableDTO> entregables(Long clienteIdParam, Long proyectoId) {
        Usuario usuario = usuarioActual();
        Long clienteId = resolverClienteId(clienteIdParam);
        List<Entregable> entregables;

        if (proyectoId != null) {
            Proyecto proyecto = proyectoRepository.findById(proyectoId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proyecto no encontrado"));
            if (usuario != null && usuario.getRol() == Usuario.Rol.CLIENTE) {
                validarProyectoDelCliente(proyecto, usuario);
            }
            List<Entregable> resultado = new ArrayList<>();
            for (Tarea tarea : tareaRepository.findByProyectoId(proyectoId)) {
                resultado.addAll(entregableRepository.findByTareaId(tarea.getId()));
            }
            entregables = resultado;
        } else if (clienteId != null) {
            entregables = entregableRepository.findByClienteId(clienteId);
        } else {
            entregables = entregableRepository.findAll();
        }

        return entregables.stream().map(this::convertEntregable).collect(Collectors.toList());
    }

    private PortalEntregableDTO convertEntregable(Entregable e) {
        Tarea tarea = e.getTarea();
        Proyecto proyecto = tarea != null ? tarea.getProyecto() : null;
        return new PortalEntregableDTO(e.getId(), e.getNombreArchivo(), e.getComentario(), e.getVersion(),
                e.getEstado() != null ? e.getEstado().name() : null, e.getFechaEntrega(),
                proyecto != null ? proyecto.getId() : null,
                proyecto != null ? proyecto.getNombre() : null,
                tarea != null ? tarea.getId() : null,
                tarea != null ? tarea.getNombre() : null,
                e.getSubidoPor() != null ? e.getSubidoPor().getNombre() : null,
                null);
    }

    // ===== REVISIONES PENDIENTES =====
    @Transactional(readOnly = true)
    public List<PortalRevisionDTO> revisionesPendientes(Long clienteIdParam) {
        Long clienteId = resolverClienteId(clienteIdParam);
        List<Entregable> todos = (clienteId != null) ? entregableRepository.findByClienteId(clienteId)
                : entregableRepository.findAll();
        return todos.stream()
                .filter(e -> e.getEstado() == Entregable.Estado.EN_REVISION
                        || e.getEstado() == Entregable.Estado.CAMBIOS_SOLICITADOS)
                .map(this::convertRevision)
                .collect(Collectors.toList());
    }

    private PortalRevisionDTO convertRevision(Entregable e) {
        RevisionEntregable ultima = e.getRevisiones().stream()
                .max(Comparator.comparing(RevisionEntregable::getFecha))
                .orElse(null);
        Tarea tarea = e.getTarea();
        Proyecto proyecto = tarea != null ? tarea.getProyecto() : null;
        return new PortalRevisionDTO(e.getId(), e.getNombreArchivo(), e.getVersion(),
                e.getEstado() != null ? e.getEstado().name() : null, e.getFechaEntrega(),
                proyecto != null ? proyecto.getId() : null,
                proyecto != null ? proyecto.getNombre() : null,
                tarea != null ? tarea.getNombre() : null,
                ultima != null && ultima.getAccion() != null ? ultima.getAccion().name() : null,
                ultima != null ? ultima.getComentario() : null,
                ultima != null && ultima.getUsuario() != null ? ultima.getUsuario().getNombre() : null,
                ultima != null ? ultima.getFecha() : null,
                e.getEstado() == Entregable.Estado.EN_REVISION);
    }

    // ===== APROBAR ENTREGA =====
    @Transactional
    public PortalRevisionDTO aprobarEntrega(Long entregableId) {
        Entregable entregable = getEntregableEntityById(entregableId);
        Usuario usuario = validarPropiedadEntregable(entregable);

        if (entregable.getEstado() != Entregable.Estado.EN_REVISION) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solo se puede aprobar un entregable en revisión");
        }
        entregable.setEstado(Entregable.Estado.APROBADO);
        RevisionEntregable revision = new RevisionEntregable();
        revision.setVersion(entregable.getVersion());
        revision.setAccion(RevisionEntregable.Accion.APROBAR);
        revision.setComentario("Aprobado por el cliente");
        revision.setUsuario(usuario);
        revision.setFecha(LocalDateTime.now());
        entregable.addRevision(revision);
        entregable.setUpdatedAt(LocalDateTime.now());
        entregableRepository.save(entregable);

        auditoriaService.registrar("APROBAR_ENTREGABLE_CLIENTE", "ENTREGABLE", entregableId,
                "Entregable aprobado por cliente - v" + entregable.getVersion() + " - " + entregable.getNombreArchivo());
        notificarResponsables(entregable, "Entregable aprobado por el cliente",
                "El cliente aprobó el entregable \"" + entregable.getNombreArchivo() + "\" (v" + entregable.getVersion() + ")");
        return convertRevision(entregable);
    }

    // ===== SOLICITAR CAMBIOS =====
    @Transactional
    public PortalRevisionDTO solicitarCambiosEntrega(Long entregableId, String comentario) {
        Entregable entregable = getEntregableEntityById(entregableId);
        Usuario usuario = validarPropiedadEntregable(entregable);

        if (entregable.getEstado() != Entregable.Estado.EN_REVISION) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Solo se pueden solicitar cambios a un entregable en revisión");
        }
        entregable.setEstado(Entregable.Estado.CAMBIOS_SOLICITADOS);
        RevisionEntregable revision = new RevisionEntregable();
        revision.setVersion(entregable.getVersion());
        revision.setAccion(RevisionEntregable.Accion.SOLICITAR_CAMBIOS);
        revision.setComentario(comentario);
        revision.setUsuario(usuario);
        revision.setFecha(LocalDateTime.now());
        entregable.addRevision(revision);
        entregable.setUpdatedAt(LocalDateTime.now());
        entregableRepository.save(entregable);

        auditoriaService.registrar("SOLICITAR_CAMBIOS_CLIENTE", "ENTREGABLE", entregableId,
                "Cambios solicitados por cliente - v" + entregable.getVersion() + " - " + entregable.getNombreArchivo());
        String mensaje = "El cliente solicitó cambios en el entregable \"" + entregable.getNombreArchivo()
                + "\" (v" + entregable.getVersion() + ")"
                + (comentario != null && !comentario.isBlank() ? ": " + comentario : "");
        notificarResponsables(entregable, "Cambios solicitados por el cliente", mensaje);
        return convertRevision(entregable);
    }

    // ===== PAGOS =====
    @Transactional(readOnly = true)
    public List<PortalPagoDTO> pagos(Long clienteIdParam) {
        Long clienteId = resolverClienteId(clienteIdParam);
        List<Pago> pagos;
        if (clienteId != null) {
            pagos = pagoRepository.findByClienteId(clienteId).stream()
                    .filter(p -> p.getTipoMovimiento() == Pago.TipoMovimiento.COBRO_CLIENTE)
                    .collect(Collectors.toList());
        } else {
            pagos = pagoRepository.findByTipoMovimiento(Pago.TipoMovimiento.COBRO_CLIENTE);
        }
        return pagos.stream().map(p -> new PortalPagoDTO(
                p.getId(), p.getDescripcion(), p.getMontoTotal(), p.getMontoPagado(), p.getSaldoPendiente(),
                p.getEstado() != null ? p.getEstado().name() : null,
                p.getProyecto() != null ? p.getProyecto().getId() : null,
                p.getProyecto() != null ? p.getProyecto().getNombre() : null,
                p.getFechaCreacion(), p.getFechaUltimoAbono()
        )).collect(Collectors.toList());
    }

    // ===== CALENDARIO =====
    @Transactional(readOnly = true)
    public List<PortalCalendarioDTO> calendario(Long clienteIdParam) {
        Long clienteId = resolverClienteId(clienteIdParam);
        List<CalendarioPublicacion> publicaciones = (clienteId != null)
                ? calendarioPublicacionRepository.findByProyecto_ClienteIdOrderByFechaPublicacionAsc(clienteId)
                : calendarioPublicacionRepository.findAll();
        return publicaciones.stream()
                .sorted(Comparator.comparing(CalendarioPublicacion::getFechaPublicacion))
                .map(c -> new PortalCalendarioDTO(
                        c.getId(), c.getTitulo(), c.getDescripcion(),
                        c.getCanal() != null ? c.getCanal().name() : null,
                        c.getTipoContenido() != null ? c.getTipoContenido().name() : null,
                        c.getFechaPublicacion(), c.getHoraPublicacion(),
                        c.getEstado() != null ? c.getEstado().name() : null,
                        c.getProyecto() != null ? c.getProyecto().getId() : null,
                        c.getProyecto() != null ? c.getProyecto().getNombre() : null
                )).collect(Collectors.toList());
    }

    // ===== VALIDACIÓN DE PROPIEDAD (anti cross-tenant) =====
    private Long resolverClienteId(Long clienteIdParam) {
        Usuario usuario = usuarioActual();
        if (usuario != null && usuario.getRol() == Usuario.Rol.CLIENTE) {
            Long clienteId = usuario.getCliente() != null ? usuario.getCliente().getId() : null;
            if (clienteId == null) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Su usuario no está vinculado a ningún cliente");
            }
            return clienteId;
        }
        return clienteIdParam;
    }

    private Usuario validarPropiedadEntregable(Entregable entregable) {
        Usuario usuario = usuarioActual();
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tiene acceso a este recurso");
        }
        if (usuario.getRol() == Usuario.Rol.CLIENTE) {
            Long usuarioClienteId = usuario.getCliente() != null ? usuario.getCliente().getId() : null;
            Long entregableClienteId = entregable.getTarea().getProyecto().getCliente().getId();
            if (usuarioClienteId == null || !entregableClienteId.equals(usuarioClienteId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tiene acceso a este recurso");
            }
        }
        return usuario;
    }

    private void validarProyectoDelCliente(Proyecto proyecto, Usuario usuario) {
        Long usuarioClienteId = usuario.getCliente() != null ? usuario.getCliente().getId() : null;
        Long proyectoClienteId = proyecto.getCliente().getId();
        if (usuarioClienteId == null || !proyectoClienteId.equals(usuarioClienteId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tiene acceso a este recurso");
        }
    }

    // ===== UTILIDADES =====
    private void notificarResponsables(Entregable entregable, String titulo, String mensaje) {
        List<Usuario> destinatarios = new ArrayList<>();
        if (entregable.getSubidoPor() != null) {
            destinatarios.add(entregable.getSubidoPor());
        }
        if (entregable.getTarea() != null && entregable.getTarea().getProyecto() != null
                && entregable.getTarea().getProyecto().getManager() != null) {
            destinatarios.add(entregable.getTarea().getProyecto().getManager());
        }
        List<Usuario> unicos = new ArrayList<>();
        for (Usuario u : destinatarios) {
            if (unicos.stream().noneMatch(x -> x.getId().equals(u.getId()))) {
                unicos.add(u);
            }
        }
        for (Usuario u : unicos) {
            notificacionService.crear(u, Notificacion.Tipo.ENTREGABLE, titulo, mensaje,
                    "ENTREGABLE:" + entregable.getId());
        }
    }

    private Entregable getEntregableEntityById(Long id) {
        return entregableRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Entregable no encontrado"));
    }

    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
            return usuarioRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return null;
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}