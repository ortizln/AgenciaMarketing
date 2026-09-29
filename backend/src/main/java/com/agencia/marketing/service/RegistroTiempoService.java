package com.agencia.marketing.service;

import com.agencia.marketing.dto.RegistroTiempoDTO;
import com.agencia.marketing.entity.RegistroTiempo;
import com.agencia.marketing.entity.Tarea;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.RegistroTiempoRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RegistroTiempoService {

    @Autowired
    private RegistroTiempoRepository registroTiempoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TareaService tareaService;

    @Autowired
    private AuditoriaService auditoriaService;

    @Transactional
    public RegistroTiempoDTO iniciarRegistro(Long tareaId) {
        Usuario usuario = usuarioActual();
        if (usuario == null) {
            throw new RuntimeException("Usuario autenticado no encontrado");
        }
        if (registroTiempoRepository.existsByUsuarioIdAndEstado(usuario.getId(), RegistroTiempo.Estado.EN_PROGRESO)) {
            throw new RuntimeException("Ya tienes un registro de tiempo en progreso");
        }
        Tarea tarea = tareaService.getTareaEntityById(tareaId);

        RegistroTiempo registro = new RegistroTiempo();
        registro.setTarea(tarea);
        registro.setUsuario(usuario);
        registro.setInicio(LocalDateTime.now());
        registro.setEstado(RegistroTiempo.Estado.EN_PROGRESO);
        registro = registroTiempoRepository.save(registro);

        auditoriaService.registrar("INICIAR_TIEMPO", "REGISTRO_TIEMPO", registro.getId(),
                "Inicio de temporizador - tarea: " + tarea.getNombre());
        return convertToDTO(registro);
    }

    @Transactional
    public RegistroTiempoDTO finalizarRegistro(Long registroId) {
        RegistroTiempo registro = getRegistroEntityById(registroId);
        if (registro.getEstado() == RegistroTiempo.Estado.FINALIZADO) {
            throw new RuntimeException("El registro de tiempo ya fue finalizado");
        }
        if (registro.getEstado() == RegistroTiempo.Estado.CANCELADO) {
            throw new RuntimeException("No se puede finalizar un registro cancelado");
        }
        registro.setFin(LocalDateTime.now());
        long minutos = Duration.between(registro.getInicio(), registro.getFin()).toMinutes();
        registro.setMinutos((int) minutos);
        registro.setEstado(RegistroTiempo.Estado.FINALIZADO);
        registro = registroTiempoRepository.save(registro);

        auditoriaService.registrar("FINALIZAR_TIEMPO", "REGISTRO_TIEMPO", registro.getId(),
                "Fin de temporizador - tarea: " + registro.getTarea().getNombre()
                        + " - minutos: " + registro.getMinutos());
        return convertToDTO(registro);
    }

    @Transactional
    public RegistroTiempoDTO cancelarRegistro(Long registroId) {
        RegistroTiempo registro = getRegistroEntityById(registroId);
        if (registro.getEstado() == RegistroTiempo.Estado.FINALIZADO) {
            throw new RuntimeException("No se puede cancelar un registro finalizado");
        }
        registro.setEstado(RegistroTiempo.Estado.CANCELADO);
        registro = registroTiempoRepository.save(registro);

        auditoriaService.registrar("CANCELAR_TIEMPO", "REGISTRO_TIEMPO", registro.getId(),
                "Registro de tiempo cancelado - tarea: " + registro.getTarea().getNombre());
        return convertToDTO(registro);
    }

    @Transactional
    public RegistroTiempoDTO registrarConDatos(Long tareaId, LocalDateTime inicio, LocalDateTime fin, String descripcion) {
        Usuario usuario = usuarioActual();
        if (usuario == null) {
            throw new RuntimeException("Usuario autenticado no encontrado");
        }
        Tarea tarea = tareaService.getTareaEntityById(tareaId);

        RegistroTiempo registro = new RegistroTiempo();
        registro.setTarea(tarea);
        registro.setUsuario(usuario);
        registro.setInicio(inicio != null ? inicio : LocalDateTime.now());
        registro.setFin(fin);
        registro.setDescripcion(descripcion);
        if (fin != null && fin.isAfter(registro.getInicio())) {
            registro.setMinutos((int) Duration.between(registro.getInicio(), fin).toMinutes());
            registro.setEstado(RegistroTiempo.Estado.FINALIZADO);
        } else {
            registro.setEstado(RegistroTiempo.Estado.EN_PROGRESO);
        }
        registro = registroTiempoRepository.save(registro);

        auditoriaService.registrar("REGISTRAR_TIEMPO", "REGISTRO_TIEMPO", registro.getId(),
                "Registro con datos - tarea: " + tarea.getNombre());
        return convertToDTO(registro);
    }

    public List<RegistroTiempoDTO> listarPorUsuario(Long usuarioId) {
        return registroTiempoRepository.findByUsuarioIdOrderByInicioDesc(usuarioId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<RegistroTiempoDTO> listarPorTarea(Long tareaId) {
        return registroTiempoRepository.findByTareaIdOrderByInicioDesc(tareaId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public boolean esActivo(Long usuarioId) {
        return registroTiempoRepository.existsByUsuarioIdAndEstado(usuarioId, RegistroTiempo.Estado.EN_PROGRESO);
    }

    public boolean esActivoUsuarioActual() {
        Usuario usuario = usuarioActual();
        return usuario != null && esActivo(usuario.getId());
    }

    public int minutosPorTarea(Long tareaId) {
        return registroTiempoRepository.findByTareaIdOrderByInicioDesc(tareaId).stream()
                .filter(r -> r.getEstado() == RegistroTiempo.Estado.FINALIZADO && r.getMinutos() != null)
                .mapToInt(RegistroTiempo::getMinutos)
                .sum();
    }

    public RegistroTiempo getRegistroEntityById(Long registroId) {
        return registroTiempoRepository.findById(registroId)
                .orElseThrow(() -> new RuntimeException("Registro de tiempo no encontrado"));
    }

    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
            return usuarioRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return null;
    }

    private RegistroTiempoDTO convertToDTO(RegistroTiempo r) {
        RegistroTiempoDTO dto = new RegistroTiempoDTO();
        dto.setId(r.getId());
        dto.setTareaId(r.getTarea().getId());
        dto.setTareaNombre(r.getTarea().getNombre());
        dto.setUsuarioId(r.getUsuario().getId());
        dto.setUsuarioNombre(r.getUsuario().getNombre());
        dto.setInicio(r.getInicio());
        dto.setFin(r.getFin());
        dto.setMinutos(r.getMinutos());
        dto.setDescripcion(r.getDescripcion());
        dto.setEstado(r.getEstado());
        dto.setActivo(r.getEstado() == RegistroTiempo.Estado.EN_PROGRESO);
        return dto;
    }
}