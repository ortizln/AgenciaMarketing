package com.agencia.marketing.service;

import com.agencia.marketing.dto.NotificacionDTO;
import com.agencia.marketing.entity.Notificacion;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.NotificacionRepository;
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
public class NotificacionService {

    @Autowired
    private NotificacionRepository notificacionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<NotificacionDTO> listarPorUsuario(Long usuarioId) {
        return notificacionRepository.findByUsuarioIdOrderByFechaDesc(usuarioId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<NotificacionDTO> listarNoLeidas(Long usuarioId) {
        return notificacionRepository.findByUsuarioIdAndLeidaFalseOrderByFechaDesc(usuarioId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public long countNoLeidas(Long usuarioId) {
        return notificacionRepository.countByUsuarioIdAndLeidaFalse(usuarioId);
    }

    @Transactional
    public NotificacionDTO marcarLeida(Long id) {
        Notificacion notificacion = notificacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notificación no encontrada"));
        notificacion.setLeida(true);
        notificacion = notificacionRepository.save(notificacion);
        return convertToDTO(notificacion);
    }

    @Transactional
    public int marcarTodasLeidas(Long usuarioId) {
        List<Notificacion> noLeidas = notificacionRepository.findByUsuarioIdAndLeidaFalseOrderByFechaDesc(usuarioId);
        noLeidas.forEach(n -> n.setLeida(true));
        notificacionRepository.saveAll(noLeidas);
        return noLeidas.size();
    }

    @Transactional
    public NotificacionDTO crear(Usuario usuario, Notificacion.Tipo tipo, String titulo, String mensaje, String referencia) {
        Notificacion notificacion = new Notificacion();
        notificacion.setUsuario(usuario);
        notificacion.setTipo(tipo);
        notificacion.setTitulo(titulo);
        notificacion.setMensaje(mensaje);
        notificacion.setReferencia(referencia);
        notificacion.setLeida(false);
        notificacion.setFecha(LocalDateTime.now());
        notificacion = notificacionRepository.save(notificacion);
        return convertToDTO(notificacion);
    }

    public Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
            return usuarioRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return null;
    }

    private NotificacionDTO convertToDTO(Notificacion n) {
        NotificacionDTO dto = new NotificacionDTO();
        dto.setId(n.getId());
        dto.setUsuarioId(n.getUsuario() != null ? n.getUsuario().getId() : null);
        dto.setTipo(n.getTipo());
        dto.setTitulo(n.getTitulo());
        dto.setMensaje(n.getMensaje());
        dto.setReferencia(n.getReferencia());
        dto.setLeida(n.getLeida());
        dto.setFecha(n.getFecha());
        return dto;
    }
}