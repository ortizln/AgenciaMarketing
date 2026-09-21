package com.agencia.marketing.service;

import com.agencia.marketing.entity.Auditoria;
import com.agencia.marketing.repository.AuditoriaRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditoriaService {

    @Autowired
    private AuditoriaRepository auditoriaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public void registrar(String accion, String entidad, Long entidadId, String detalle) {
        try {
            Auditoria auditoria = new Auditoria();
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
                String email = userDetails.getUsername();
                auditoria.setUsuario(email);
                auditoria.setRol(auth.getAuthorities().isEmpty() ? null
                        : auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", ""));
                auditoria.setUsuarioId(usuarioRepository.findByEmail(email).map(u -> u.getId()).orElse(null));
            }
            auditoria.setAccion(accion);
            auditoria.setEntidad(entidad);
            auditoria.setEntidadId(entidadId);
            auditoria.setDetalle(detalle);
            auditoria.setIp(obtenerIp());
            auditoriaRepository.save(auditoria);
        } catch (Exception e) {
            // Auditoría nunca debe romper la operación principal
            System.err.println("[Auditoria] Error al registrar: " + e.getMessage());
        }
    }

    private String obtenerIp() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (ip != null && !ip.isEmpty()) {
                    return ip.split(",")[0].trim();
                }
                return request.getRemoteAddr();
            }
        } catch (Exception ignored) {}
        return null;
    }
}