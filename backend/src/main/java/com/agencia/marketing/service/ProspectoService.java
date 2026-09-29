package com.agencia.marketing.service;

import com.agencia.marketing.dto.ProspectoDTO;
import com.agencia.marketing.entity.Notificacion;
import com.agencia.marketing.entity.Prospecto;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.ProspectoRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProspectoService {

    @Autowired
    private ProspectoRepository prospectoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private NotificacionService notificacionService;

    public List<ProspectoDTO> listar(String estado, Long asignadoAId) {
        List<Prospecto> prospectos;
        if (estado != null && !estado.isEmpty() && asignadoAId != null) {
            try {
                Prospecto.Estado est = Prospecto.Estado.valueOf(estado);
                prospectos = prospectoRepository.findByEstadoInAndAsignadoAId(List.of(est), asignadoAId);
            } catch (Exception e) {
                prospectos = prospectoRepository.findByAsignadoAIdOrderByFechaCreacionDesc(asignadoAId);
            }
        } else if (estado != null && !estado.isEmpty()) {
            try {
                Prospecto.Estado est = Prospecto.Estado.valueOf(estado);
                prospectos = prospectoRepository.findByEstadoOrderByFechaCreacionDesc(est);
            } catch (Exception e) {
                prospectos = prospectoRepository.findAll().stream()
                        .sorted((a, b) -> {
                            if (a.getFechaCreacion() == null || b.getFechaCreacion() == null) {
                                return 0;
                            }
                            return b.getFechaCreacion().compareTo(a.getFechaCreacion());
                        })
                        .collect(Collectors.toList());
            }
        } else if (asignadoAId != null) {
            prospectos = prospectoRepository.findByAsignadoAIdOrderByFechaCreacionDesc(asignadoAId);
        } else {
            prospectos = prospectoRepository.findAll().stream()
                    .sorted((a, b) -> {
                        if (a.getFechaCreacion() == null || b.getFechaCreacion() == null) {
                            return 0;
                        }
                        return b.getFechaCreacion().compareTo(a.getFechaCreacion());
                    })
                    .collect(Collectors.toList());
        }
        return prospectos.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public ProspectoDTO getById(Long id) {
        return convertToDTO(getEntityById(id));
    }

    @Transactional
    public ProspectoDTO crear(ProspectoDTO dto) {
        Prospecto prospecto = new Prospecto();
        prospecto.setNombre(dto.getNombre());
        prospecto.setEmpresa(dto.getEmpresa());
        prospecto.setEmail(dto.getEmail());
        prospecto.setTelefono(dto.getTelefono());
        prospecto.setSector(dto.getSector());
        prospecto.setFuente(dto.getFuente() != null ? dto.getFuente() : Prospecto.Fuente.OTRO);
        prospecto.setEstado(Prospecto.Estado.NUEVO);
        prospecto.setValorEstimado(dto.getValorEstimado() != null ? dto.getValorEstimado() : 0.0);
        prospecto.setProbabilidad(dto.getProbabilidad() != null ? dto.getProbabilidad() : 0);
        prospecto.setNotas(dto.getNotas());
        prospecto.setFechaProximoContacto(dto.getFechaProximoContacto());
        if (dto.getAsignadoAId() != null) {
            Usuario asignado = usuarioRepository.findById(dto.getAsignadoAId())
                    .orElseThrow(() -> new RuntimeException("Usuario asignado no encontrado"));
            prospecto.setAsignadoA(asignado);
        }
        prospecto = prospectoRepository.save(prospecto);
        auditoriaService.registrar("CREAR_PROSPECTO", "PROSPECTO", prospecto.getId(),
                "Prospecto: " + prospecto.getNombre());
        if (prospecto.getAsignadoA() != null) {
            try {
                notificacionService.crear(prospecto.getAsignadoA(), Notificacion.Tipo.SISTEMA,
                        "Prospecto asignado",
                        "Se te ha asignado el prospecto " + prospecto.getNombre(),
                        "/prospectos/" + prospecto.getId());
            } catch (Exception ignored) {
            }
        }
        return convertToDTO(prospecto);
    }

    @Transactional
    public ProspectoDTO actualizar(Long id, ProspectoDTO dto) {
        Prospecto prospecto = getEntityById(id);
        Prospecto.Estado estadoAnterior = prospecto.getEstado();
        if (dto.getNombre() != null) {
            prospecto.setNombre(dto.getNombre());
        }
        prospecto.setEmpresa(dto.getEmpresa());
        prospecto.setEmail(dto.getEmail());
        prospecto.setTelefono(dto.getTelefono());
        prospecto.setSector(dto.getSector());
        if (dto.getFuente() != null) {
            prospecto.setFuente(dto.getFuente());
        }
        if (dto.getEstado() != null) {
            validarTransicionEstado(estadoAnterior, dto.getEstado());
            prospecto.setEstado(dto.getEstado());
        }
        if (dto.getValorEstimado() != null) {
            prospecto.setValorEstimado(dto.getValorEstimado());
        }
        if (dto.getProbabilidad() != null) {
            prospecto.setProbabilidad(dto.getProbabilidad());
        }
        prospecto.setNotas(dto.getNotas());
        prospecto.setFechaProximoContacto(dto.getFechaProximoContacto());
        if (dto.getAsignadoAId() != null) {
            Usuario asignado = usuarioRepository.findById(dto.getAsignadoAId())
                    .orElseThrow(() -> new RuntimeException("Usuario asignado no encontrado"));
            prospecto.setAsignadoA(asignado);
        } else if (dto.getAsignadoAId() == null && dto.getAsignadoANombre() != null && dto.getAsignadoANombre().isEmpty()) {
            prospecto.setAsignadoA(null);
        }
        prospecto = prospectoRepository.save(prospecto);
        auditoriaService.registrar("ACTUALIZAR_PROSPECTO", "PROSPECTO", prospecto.getId(),
                "Prospecto actualizado: " + prospecto.getNombre());
        if (prospecto.getEstado() == Prospecto.Estado.GANADO && estadoAnterior != Prospecto.Estado.GANADO) {
            try {
                if (prospecto.getAsignadoA() != null) {
                    notificacionService.crear(prospecto.getAsignadoA(), Notificacion.Tipo.SISTEMA,
                            "Prospecto ganado",
                            "El prospecto " + prospecto.getNombre() + " ha pasado a GANADO",
                            "/prospectos/" + prospecto.getId());
                }
            } catch (Exception ignored) {
            }
        }
        return convertToDTO(prospecto);
    }

    @Transactional
    public void eliminar(Long id) {
        Prospecto prospecto = getEntityById(id);
        String nombre = prospecto.getNombre();
        prospectoRepository.delete(prospecto);
        auditoriaService.registrar("ELIMINAR_PROSPECTO", "PROSPECTO", id, "Prospecto: " + nombre);
    }

    public Map<String, Long> countPorEstado() {
        Map<String, Long> map = new HashMap<>();
        for (Prospecto.Estado e : Prospecto.Estado.values()) {
            map.put(e.name(), prospectoRepository.countByEstado(e));
        }
        return map;
    }

    public double tazaConversion() {
        long ganado = prospectoRepository.countByEstado(Prospecto.Estado.GANADO);
        long perdido = prospectoRepository.countByEstado(Prospecto.Estado.PERDIDO);
        long inactivo = prospectoRepository.countByEstado(Prospecto.Estado.INACTIVO);
        long denom = ganado + perdido + inactivo;
        if (denom <= 0) {
            return 0.0;
        }
        return (ganado * 100.0) / (double) denom;
    }

    public double pipelineTotal() {
        double total = 0.0;
        List<Prospecto.Estado> pipe = List.of(
                Prospecto.Estado.NUEVO,
                Prospecto.Estado.CONTACTADO,
                Prospecto.Estado.EN_NEGOCIACION
        );
        List<Prospecto> all = prospectoRepository.findAll();
        for (Prospecto p : all) {
            if (p.getEstado() != null && pipe.contains(p.getEstado())) {
                double val = p.getValorEstimado() != null ? p.getValorEstimado() : 0.0;
                int prob = p.getProbabilidad() != null ? p.getProbabilidad() : 0;
                if (prob < 0) {
                    prob = 0;
                }
                if (prob > 100) {
                    prob = 100;
                }
                total += (val * (double) prob) / 100.0;
            }
        }
        return total;
    }

    public Prospecto getEntityById(Long id) {
        return prospectoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prospecto no encontrado"));
    }

    private void validarTransicionEstado(Prospecto.Estado anterior, Prospecto.Estado nuevo) {
        if (anterior == null || nuevo == null) {
            return;
        }
        if (anterior == Prospecto.Estado.INACTIVO) {
            return;
        }
        if (anterior == Prospecto.Estado.GANADO && nuevo != Prospecto.Estado.GANADO) {
            return;
        }
        if (anterior == Prospecto.Estado.PERDIDO && nuevo != Prospecto.Estado.PERDIDO) {
            return;
        }
    }

    private ProspectoDTO convertToDTO(Prospecto prospecto) {
        if (prospecto == null) {
            return null;
        }
        ProspectoDTO dto = new ProspectoDTO();
        dto.setId(prospecto.getId());
        dto.setNombre(prospecto.getNombre());
        dto.setEmpresa(prospecto.getEmpresa());
        dto.setEmail(prospecto.getEmail());
        dto.setTelefono(prospecto.getTelefono());
        dto.setSector(prospecto.getSector());
        dto.setFuente(prospecto.getFuente());
        dto.setEstado(prospecto.getEstado());
        dto.setValorEstimado(prospecto.getValorEstimado());
        dto.setProbabilidad(prospecto.getProbabilidad());
        dto.setNotas(prospecto.getNotas());
        if (prospecto.getAsignadoA() != null) {
            dto.setAsignadoAId(prospecto.getAsignadoA().getId());
            dto.setAsignadoANombre(prospecto.getAsignadoA().getNombre());
        }
        dto.setFechaProximoContacto(prospecto.getFechaProximoContacto());
        dto.setFechaCreacion(prospecto.getFechaCreacion());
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
