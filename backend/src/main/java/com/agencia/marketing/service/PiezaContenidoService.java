package com.agencia.marketing.service;

import com.agencia.marketing.dto.PiezaContenidoDTO;
import com.agencia.marketing.entity.CalendarioPublicacion;
import com.agencia.marketing.entity.PiezaContenido;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.PiezaContenidoRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PiezaContenidoService {

    @Autowired
    private PiezaContenidoRepository piezaContenidoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CalendarioPublicacionService calendarioPublicacionService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private AuditoriaService auditoriaService;

    public List<PiezaContenidoDTO> listarPorPublicacion(Long publicacionId) {
        return piezaContenidoRepository.findByPublicacionIdOrderByVersionDesc(publicacionId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PiezaContenidoDTO subirPieza(Long publicacionId, MultipartFile archivo, String descripcion) {
        CalendarioPublicacion publicacion = calendarioPublicacionService.getCalendarioPublicacionEntityById(publicacionId);
        String storedName = fileStorageService.store(archivo);

        int version = 1;
        PiezaContenido ultima = piezaContenidoRepository
                .findFirstByPublicacionIdOrderByVersionDesc(publicacionId).orElse(null);
        if (ultima != null && ultima.getVersion() != null) {
            version = ultima.getVersion() + 1;
        }

        PiezaContenido pieza = new PiezaContenido();
        pieza.setPublicacion(publicacion);
        pieza.setArchivo(storedName);
        pieza.setDescripcion(descripcion);
        pieza.setVersion(version);
        pieza.setFechaCreacion(LocalDateTime.now());
        pieza.setCreador(usuarioActual());

        pieza = piezaContenidoRepository.save(pieza);
        auditoriaService.registrar("SUBIR_PIEZA", "PIEZA_CONTENIDO", pieza.getId(),
                "Pieza v" + version + " - publicación: " + publicacion.getTitulo());

        if (publicacion.getEstado() == CalendarioPublicacion.Estado.PLANEADA
                || publicacion.getEstado() == CalendarioPublicacion.Estado.EN_PREPARACION) {
            calendarioPublicacionService.actualizarEstadoInterno(publicacionId, CalendarioPublicacion.Estado.EN_REVISION);
        }
        return convertToDTO(pieza);
    }

    @Transactional
    public void eliminarPieza(Long id) {
        PiezaContenido pieza = getPiezaEntityById(id);
        if (pieza.getArchivo() != null) {
            fileStorageService.delete(pieza.getArchivo());
        }
        piezaContenidoRepository.delete(pieza);
        auditoriaService.registrar("ELIMINAR_PIEZA", "PIEZA_CONTENIDO", id,
                "Pieza eliminada: " + pieza.getArchivo());
    }

    public PiezaContenido getPiezaEntityById(Long id) {
        return piezaContenidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pieza de contenido no encontrada"));
    }

    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
            return usuarioRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return null;
    }

    private PiezaContenidoDTO convertToDTO(PiezaContenido p) {
        PiezaContenidoDTO dto = new PiezaContenidoDTO();
        dto.setId(p.getId());
        dto.setPublicacionId(p.getPublicacion() != null ? p.getPublicacion().getId() : null);
        dto.setArchivo(p.getArchivo());
        dto.setDescripcion(p.getDescripcion());
        dto.setVersion(p.getVersion());
        dto.setFechaCreacion(p.getFechaCreacion());
        dto.setCreadorNombre(p.getCreador() != null ? p.getCreador().getNombre() : null);
        return dto;
    }
}