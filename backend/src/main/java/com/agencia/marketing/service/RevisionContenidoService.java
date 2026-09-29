package com.agencia.marketing.service;

import com.agencia.marketing.dto.RevisionContenidoDTO;
import com.agencia.marketing.entity.CalendarioPublicacion;
import com.agencia.marketing.entity.Notificacion;
import com.agencia.marketing.entity.PiezaContenido;
import com.agencia.marketing.entity.RevisionContenido;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.RevisionContenidoRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RevisionContenidoService {

    @Autowired
    private RevisionContenidoRepository revisionContenidoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PiezaContenidoService piezaContenidoService;

    @Autowired
    private CalendarioPublicacionService calendarioPublicacionService;

    @Autowired
    private NotificacionService notificacionService;

    @Autowired
    private AuditoriaService auditoriaService;

    public List<RevisionContenidoDTO> listarRevisiones(Long piezaId) {
        return revisionContenidoRepository.findByPiezaIdOrderByFechaDesc(piezaId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public RevisionContenidoDTO crearRevision(Long piezaId, String estado, String comentario) {
        PiezaContenido pieza = piezaContenidoService.getPiezaEntityById(piezaId);
        RevisionContenido.Estado estadoEnum = parseEstado(estado);

        RevisionContenido revision = new RevisionContenido();
        revision.setPieza(pieza);
        revision.setRevisor(usuarioActual());
        revision.setComentario(comentario);
        revision.setEstado(estadoEnum);
        revision.setFecha(LocalDateTime.now());
        revision = revisionContenidoRepository.save(revision);

        Long publicacionId = pieza.getPublicacion().getId();
        Usuario creador = pieza.getCreador();
        if (estadoEnum == RevisionContenido.Estado.APROBADO) {
            calendarioPublicacionService.actualizarEstadoInterno(publicacionId, CalendarioPublicacion.Estado.APROBADA);
            auditoriaService.registrar("APROBAR_CONTENIDO", "REVISION_CONTENIDO", revision.getId(),
                    "Pieza aprobada - publicación: " + publicacionId);
            if (creador != null) {
                notificacionService.crear(creador, Notificacion.Tipo.ENTREGABLE,
                        "Contenido aprobado",
                        "Pieza de la publicación " + publicacionId,
                        "PUBLICACION:" + publicacionId);
            }
        } else {
            calendarioPublicacionService.actualizarEstadoInterno(publicacionId, CalendarioPublicacion.Estado.EN_REVISION);
            auditoriaService.registrar("SOLICITAR_CAMBIOS_CONTENIDO", "REVISION_CONTENIDO", revision.getId(),
                    "Cambios solicitados - publicación: " + publicacionId);
            if (creador != null) {
                notificacionService.crear(creador, Notificacion.Tipo.ENTREGABLE,
                        "Cambios solicitados en contenido",
                        "Pieza de la publicación " + publicacionId,
                        "PUBLICACION:" + publicacionId);
            }
        }
        return convertToDTO(revision);
    }

    private RevisionContenido.Estado parseEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new RuntimeException("El estado de la revisión es obligatorio");
        }
        try {
            return RevisionContenido.Estado.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado de revisión no válido");
        }
    }

    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
            return usuarioRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return null;
    }

    private RevisionContenidoDTO convertToDTO(RevisionContenido r) {
        RevisionContenidoDTO dto = new RevisionContenidoDTO();
        dto.setId(r.getId());
        dto.setPiezaId(r.getPieza() != null ? r.getPieza().getId() : null);
        dto.setRevisorId(r.getRevisor() != null ? r.getRevisor().getId() : null);
        dto.setRevisorNombre(r.getRevisor() != null ? r.getRevisor().getNombre() : null);
        dto.setComentario(r.getComentario());
        dto.setEstado(r.getEstado() != null ? r.getEstado().name() : null);
        dto.setFecha(r.getFecha());
        return dto;
    }
}