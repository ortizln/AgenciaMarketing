package com.agencia.marketing.service;

import com.agencia.marketing.dto.CalendarioPublicacionDTO;
import com.agencia.marketing.dto.CalendarioPublicacionRequest;
import com.agencia.marketing.entity.CalendarioPublicacion;
import com.agencia.marketing.entity.Notificacion;
import com.agencia.marketing.entity.PiezaContenido;
import com.agencia.marketing.entity.Proyecto;
import com.agencia.marketing.entity.RevisionContenido;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.CalendarioPublicacionRepository;
import com.agencia.marketing.repository.PiezaContenidoRepository;
import com.agencia.marketing.repository.ProyectoRepository;
import com.agencia.marketing.repository.RevisionContenidoRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CalendarioPublicacionService {

    @Autowired
    private CalendarioPublicacionRepository calendarioPublicacionRepository;

    @Autowired
    private PiezaContenidoRepository piezaContenidoRepository;

    @Autowired
    private RevisionContenidoRepository revisionContenidoRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private NotificacionService notificacionService;

    @Autowired
    private AuditoriaService auditoriaService;

    // ===== CONSULTAS =====
    public List<CalendarioPublicacionDTO> listar(Long proyectoId, LocalDate desde, LocalDate hasta, String estado) {
        CalendarioPublicacion.Estado estadoEnum = parseEstado(estado);
        List<CalendarioPublicacion> lista;
        if (estadoEnum != null) {
            lista = calendarioPublicacionRepository.findByEstadoOrderByFechaPublicacionAsc(estadoEnum);
        } else {
            lista = calendarioPublicacionRepository.findAll();
        }
        return lista.stream()
                .filter(p -> proyectoId == null || p.getProyecto().getId().equals(proyectoId))
                .filter(p -> desde == null || !p.getFechaPublicacion().isBefore(desde))
                .filter(p -> hasta == null || !p.getFechaPublicacion().isAfter(hasta))
                .sorted(Comparator.comparing(CalendarioPublicacion::getFechaPublicacion))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CalendarioPublicacionDTO getById(Long id) {
        return convertToDTO(getCalendarioPublicacionEntityById(id));
    }

    public Map<String, Long> countPorEstado() {
        Map<String, Long> conteo = new LinkedHashMap<>();
        for (CalendarioPublicacion.Estado estado : CalendarioPublicacion.Estado.values()) {
            conteo.put(estado.name(), calendarioPublicacionRepository.countByEstado(estado));
        }
        return conteo;
    }

    // ===== MUTACIONES =====
    @Transactional
    public CalendarioPublicacionDTO crear(CalendarioPublicacionRequest request) {
        validar(request);
        CalendarioPublicacion publicacion = new CalendarioPublicacion();
        aplicarDatos(publicacion, request);
        publicacion.setEstado(CalendarioPublicacion.Estado.PLANEADA);
        publicacion.setFechaCreacion(LocalDateTime.now());

        publicacion = calendarioPublicacionRepository.save(publicacion);
        auditoriaService.registrar("CREAR_PUBLICACION", "CALENDARIO_PUBLICACION", publicacion.getId(),
                "Publicación: " + publicacion.getTitulo() + " - " + publicacion.getCanal());

        if (publicacion.getAsignadoA() != null) {
            notificacionService.crear(publicacion.getAsignadoA(), Notificacion.Tipo.TAREA,
                    "Nueva publicación asignada",
                    "Publicación: " + publicacion.getTitulo(),
                    "PUBLICACION:" + publicacion.getId());
        }
        return convertToDTO(publicacion);
    }

    @Transactional
    public CalendarioPublicacionDTO actualizar(Long id, CalendarioPublicacionRequest request) {
        CalendarioPublicacion publicacion = getCalendarioPublicacionEntityById(id);
        if (publicacion.getEstado() == CalendarioPublicacion.Estado.PUBLICADA) {
            throw new RuntimeException("No se puede modificar una publicación ya publicada");
        }
        validar(request);

        CalendarioPublicacion.Estado nuevoEstado = parseEstado(request.getEstado());
        if (nuevoEstado != null) {
            validarTransicion(publicacion, nuevoEstado);
            publicacion.setEstado(nuevoEstado);
            if (nuevoEstado == CalendarioPublicacion.Estado.PUBLICADA) {
                publicacion.setFechaPublicacionReal(LocalDateTime.now());
            }
        }
        aplicarDatos(publicacion, request);

        publicacion = calendarioPublicacionRepository.save(publicacion);
        auditoriaService.registrar("ACTUALIZAR_PUBLICACION", "CALENDARIO_PUBLICACION", publicacion.getId(),
                "Publicación actualizada: " + publicacion.getTitulo() + " - " + publicacion.getEstado());
        return convertToDTO(publicacion);
    }

    @Transactional
    public void eliminar(Long id) {
        CalendarioPublicacion publicacion = getCalendarioPublicacionEntityById(id);
        if (publicacion.getEstado() == CalendarioPublicacion.Estado.PUBLICADA) {
            throw new RuntimeException("No se puede eliminar una publicación publicada; cancelar primero");
        }
        String titulo = publicacion.getTitulo();
        calendarioPublicacionRepository.delete(publicacion);
        auditoriaService.registrar("ELIMINAR_PUBLICACION", "CALENDARIO_PUBLICACION", id,
                "Publicación eliminada: " + titulo);
    }

    @Transactional
    public CalendarioPublicacionDTO publicar(Long id) {
        CalendarioPublicacion publicacion = getCalendarioPublicacionEntityById(id);
        if (publicacion.getEstado() != CalendarioPublicacion.Estado.APROBADA) {
            throw new RuntimeException("Solo se puede publicar una publicación en estado APROBADA");
        }
        if (!tienePiezaAprobada(publicacion.getId())) {
            throw new RuntimeException("No se puede publicar: la publicación no tiene ninguna pieza aprobada");
        }
        publicacion.setEstado(CalendarioPublicacion.Estado.PUBLICADA);
        publicacion.setFechaPublicacionReal(LocalDateTime.now());
        publicacion = calendarioPublicacionRepository.save(publicacion);

        auditoriaService.registrar("PUBLICAR_CONTENIDO", "CALENDARIO_PUBLICACION", id,
                "Publicación publicada: " + publicacion.getTitulo());
        if (publicacion.getAsignadoA() != null) {
            notificacionService.crear(publicacion.getAsignadoA(), Notificacion.Tipo.TAREA,
                    "Publicación publicada",
                    "Publicación: " + publicacion.getTitulo(),
                    "PUBLICACION:" + publicacion.getId());
        }
        return convertToDTO(publicacion);
    }

    @Transactional
    public CalendarioPublicacionDTO cancelar(Long id) {
        CalendarioPublicacion publicacion = getCalendarioPublicacionEntityById(id);
        publicacion.setEstado(CalendarioPublicacion.Estado.CANCELADA);
        publicacion = calendarioPublicacionRepository.save(publicacion);
        auditoriaService.registrar("CANCELAR_PUBLICACION", "CALENDARIO_PUBLICACION", id,
                "Publicación cancelada: " + publicacion.getTitulo());
        return convertToDTO(publicacion);
    }

    // Cambio de estado interno usado por piezas y revisiones
    @Transactional
    public void actualizarEstadoInterno(Long id, CalendarioPublicacion.Estado estado) {
        CalendarioPublicacion publicacion = getCalendarioPublicacionEntityById(id);
        if (publicacion.getEstado() != CalendarioPublicacion.Estado.PUBLICADA) {
            publicacion.setEstado(estado);
            calendarioPublicacionRepository.save(publicacion);
        }
    }

    // ===== UTILIDADES =====
    public CalendarioPublicacion getCalendarioPublicacionEntityById(Long id) {
        return calendarioPublicacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publicación no encontrada"));
    }

    public boolean tienePiezaAprobada(Long publicacionId) {
        List<PiezaContenido> piezas = piezaContenidoRepository.findByPublicacionIdOrderByVersionDesc(publicacionId);
        for (PiezaContenido pieza : piezas) {
            if (revisionContenidoRepository.countByPiezaIdAndEstado(pieza.getId(), RevisionContenido.Estado.APROBADO) > 0) {
                return true;
            }
        }
        return false;
    }

    private void validar(CalendarioPublicacionRequest request) {
        if (request.getFechaPublicacion() == null) {
            throw new RuntimeException("La fecha de publicación es obligatoria");
        }
        if (request.getHoraPublicacion() == null) {
            throw new RuntimeException("La hora de publicación es obligatoria");
        }
        if (request.getTitulo() == null || request.getTitulo().isBlank()) {
            throw new RuntimeException("El título es obligatorio");
        }
        parseCanal(request.getCanal());
        parseTipoContenido(request.getTipoContenido());
    }

    private void validarTransicion(CalendarioPublicacion publicacion, CalendarioPublicacion.Estado nuevoEstado) {
        CalendarioPublicacion.Estado actual = publicacion.getEstado();
        if (nuevoEstado == CalendarioPublicacion.Estado.CANCELADA) {
            return;
        }
        if (actual == CalendarioPublicacion.Estado.CANCELADA) {
            throw new RuntimeException("No se puede modificar una publicación cancelada");
        }
        if (actual == CalendarioPublicacion.Estado.PUBLICADA) {
            throw new RuntimeException("No se puede modificar una publicación publicada");
        }
        if (actual == CalendarioPublicacion.Estado.APROBADA && nuevoEstado != CalendarioPublicacion.Estado.EN_REVISION
                && nuevoEstado != CalendarioPublicacion.Estado.PUBLICADA) {
            throw new RuntimeException("No se puede re-editar una publicación aprobada sin pasar a EN_REVISION");
        }
        boolean transicionValida;
        switch (actual) {
            case PLANEADA:
                transicionValida = nuevoEstado == CalendarioPublicacion.Estado.EN_PREPARACION;
                break;
            case EN_PREPARACION:
                transicionValida = nuevoEstado == CalendarioPublicacion.Estado.EN_REVISION
                        || nuevoEstado == CalendarioPublicacion.Estado.PLANEADA;
                break;
            case EN_REVISION:
                transicionValida = nuevoEstado == CalendarioPublicacion.Estado.APROBADA
                        || nuevoEstado == CalendarioPublicacion.Estado.EN_PREPARACION;
                break;
            case APROBADA:
                transicionValida = nuevoEstado == CalendarioPublicacion.Estado.PUBLICADA
                        || nuevoEstado == CalendarioPublicacion.Estado.EN_REVISION;
                break;
            default:
                transicionValida = false;
        }
        if (!transicionValida) {
            throw new RuntimeException("Transición de estado no válida: " + actual + " -> " + nuevoEstado);
        }
        if (nuevoEstado == CalendarioPublicacion.Estado.PUBLICADA && !tienePiezaAprobada(publicacion.getId())) {
            throw new RuntimeException("No se puede publicar: la publicación no tiene ninguna pieza aprobada");
        }
    }

    private void aplicarDatos(CalendarioPublicacion publicacion, CalendarioPublicacionRequest request) {
        Proyecto proyecto = proyectoRepository.findById(request.getProyectoId())
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        publicacion.setProyecto(proyecto);
        publicacion.setCanal(parseCanal(request.getCanal()));
        publicacion.setTipoContenido(parseTipoContenido(request.getTipoContenido()));
        publicacion.setTitulo(request.getTitulo());
        publicacion.setDescripcion(request.getDescripcion());
        publicacion.setFechaPublicacion(request.getFechaPublicacion());
        publicacion.setHoraPublicacion(request.getHoraPublicacion());
        publicacion.setValorEconomico(request.getValorEconomico() != null ? request.getValorEconomico() : 0.0);
        if (request.getAsignadoAId() != null) {
            Usuario asignado = usuarioRepository.findById(request.getAsignadoAId())
                    .orElseThrow(() -> new RuntimeException("Usuario asignado no encontrado"));
            publicacion.setAsignadoA(asignado);
        } else {
            publicacion.setAsignadoA(null);
        }
    }

    private CalendarioPublicacion.Canal parseCanal(String canal) {
        if (canal == null || canal.isBlank()) {
            throw new RuntimeException("El canal es obligatorio");
        }
        try {
            return CalendarioPublicacion.Canal.valueOf(canal.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Canal no válido");
        }
    }

    private CalendarioPublicacion.TipoContenido parseTipoContenido(String tipoContenido) {
        if (tipoContenido == null || tipoContenido.isBlank()) {
            throw new RuntimeException("El tipo de contenido es obligatorio");
        }
        try {
            return CalendarioPublicacion.TipoContenido.valueOf(tipoContenido.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Tipo de contenido no válido");
        }
    }

    private CalendarioPublicacion.Estado parseEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            return null;
        }
        try {
            return CalendarioPublicacion.Estado.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado no válido");
        }
    }

    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
            return usuarioRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return null;
    }

    private CalendarioPublicacionDTO convertToDTO(CalendarioPublicacion c) {
        CalendarioPublicacionDTO dto = new CalendarioPublicacionDTO();
        dto.setId(c.getId());
        dto.setProyectoId(c.getProyecto() != null ? c.getProyecto().getId() : null);
        dto.setProyectoNombre(c.getProyecto() != null ? c.getProyecto().getNombre() : null);
        dto.setCanal(c.getCanal() != null ? c.getCanal().name() : null);
        dto.setTipoContenido(c.getTipoContenido() != null ? c.getTipoContenido().name() : null);
        dto.setTitulo(c.getTitulo());
        dto.setDescripcion(c.getDescripcion());
        dto.setFechaPublicacion(c.getFechaPublicacion());
        dto.setHoraPublicacion(c.getHoraPublicacion());
        dto.setEstado(c.getEstado() != null ? c.getEstado().name() : null);
        dto.setAsignadoAId(c.getAsignadoA() != null ? c.getAsignadoA().getId() : null);
        dto.setAsignadoANombre(c.getAsignadoA() != null ? c.getAsignadoA().getNombre() : null);
        dto.setValorEconomico(c.getValorEconomico());
        dto.setFechaCreacion(c.getFechaCreacion());
        dto.setFechaPublicacionReal(c.getFechaPublicacionReal());
        dto.setTotalPiezas((int) piezaContenidoRepository.countByPublicacionId(c.getId()));
        dto.setTieneRevisionAprobada(tienePiezaAprobada(c.getId()));
        return dto;
    }
}