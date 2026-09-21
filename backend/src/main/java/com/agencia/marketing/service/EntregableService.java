package com.agencia.marketing.service;

import com.agencia.marketing.dto.EntregableDTO;
import com.agencia.marketing.dto.EntregableVersionDTO;
import com.agencia.marketing.dto.RevisionEntregableDTO;
import com.agencia.marketing.entity.Entregable;
import com.agencia.marketing.entity.EntregableVersion;
import com.agencia.marketing.entity.RevisionEntregable;
import com.agencia.marketing.entity.Tarea;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.EntregableRepository;
import com.agencia.marketing.repository.EntregableVersionRepository;
import com.agencia.marketing.repository.RevisionEntregableRepository;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EntregableService {

    @Autowired
    private EntregableRepository entregableRepository;

    @Autowired
    private EntregableVersionRepository versionRepository;

    @Autowired
    private RevisionEntregableRepository revisionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TareaService tareaService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private AuditoriaService auditoriaService;

    public List<EntregableDTO> getEntregablesByTarea(Long tareaId) {
        return entregableRepository.findByTareaId(tareaId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public EntregableDTO getEntregableById(Long id) {
        return convertToDTO(getEntregableEntityById(id));
    }

    @Transactional
    public EntregableDTO subirEntregable(Long tareaId, MultipartFile archivo, String comentario) {
        Tarea tarea = tareaService.getTareaEntityById(tareaId);
        String storedName = fileStorageService.store(archivo);

        Entregable entregable = new Entregable();
        entregable.setTarea(tarea);
        entregable.setArchivoUrl(storedName);
        entregable.setNombreArchivo(archivo.getOriginalFilename());
        entregable.setVersion(1);
        entregable.setEstado(Entregable.Estado.BORRADOR);
        entregable.setSubidoPor(usuarioActual());
        entregable.setComentario(comentario);
        entregable.setCreatedAt(LocalDateTime.now());
        entregable.setUpdatedAt(LocalDateTime.now());

        EntregableVersion primeraVersion = new EntregableVersion();
        primeraVersion.setVersion(1);
        primeraVersion.setArchivoUrl(storedName);
        primeraVersion.setNombreArchivo(archivo.getOriginalFilename());
        primeraVersion.setSubidoPor(entregable.getSubidoPor());
        primeraVersion.setComentario(comentario);
        primeraVersion.setFecha(LocalDateTime.now());
        entregable.addVersion(primeraVersion);

        entregable = entregableRepository.save(entregable);
        auditoriaService.registrar("SUBIR_ENTREGABLE", "ENTREGABLE", entregable.getId(),
                "Entregable: " + entregable.getNombreArchivo() + " (v1) - tarea: " + tarea.getNombre());
        return convertToDTO(entregable);
    }

    @Transactional
    public EntregableDTO agregarVersion(Long id, MultipartFile archivo, String comentario) {
        Entregable entregable = getEntregableEntityById(id);
        if (entregable.getEstado() == Entregable.Estado.APROBADO) {
            throw new RuntimeException("No se puede modificar un entregable aprobado");
        }
        String storedName = fileStorageService.store(archivo);
        int nuevaVersion = entregable.getVersion() + 1;

        EntregableVersion version = new EntregableVersion();
        version.setVersion(nuevaVersion);
        version.setArchivoUrl(storedName);
        version.setNombreArchivo(archivo.getOriginalFilename());
        version.setSubidoPor(usuarioActual());
        version.setComentario(comentario);
        version.setFecha(LocalDateTime.now());
        entregable.addVersion(version);

        entregable.setArchivoUrl(storedName);
        entregable.setNombreArchivo(archivo.getOriginalFilename());
        entregable.setVersion(nuevaVersion);
        entregable.setEstado(Entregable.Estado.BORRADOR);
        entregable.setSubidoPor(version.getSubidoPor());
        entregable.setComentario(comentario);
        entregable.setFechaEntrega(LocalDateTime.now());
        entregable.setUpdatedAt(LocalDateTime.now());

        entregable = entregableRepository.save(entregable);
        auditoriaService.registrar("NUEVA_VERSION", "ENTREGABLE", id,
                "Entregable v" + nuevaVersion + ": " + archivo.getOriginalFilename());
        return convertToDTO(entregable);
    }

    @Transactional
    public EntregableDTO revisar(Long id, RevisionEntregable.Accion accion, String comentario) {
        Entregable entregable = getEntregableEntityById(id);

        switch (accion) {
            case ENVIAR_REVISION:
                if (entregable.getEstado() != Entregable.Estado.BORRADOR
                        && entregable.getEstado() != Entregable.Estado.CAMBIOS_SOLICITADOS) {
                    throw new RuntimeException("Solo se puede enviar a revisión desde BORRADOR o CAMBIOS_SOLICITADOS");
                }
                entregable.setEstado(Entregable.Estado.EN_REVISION);
                break;
            case SOLICITAR_CAMBIOS:
                if (entregable.getEstado() != Entregable.Estado.EN_REVISION) {
                    throw new RuntimeException("Solo se pueden solicitar cambios a un entregable en revisión");
                }
                entregable.setEstado(Entregable.Estado.CAMBIOS_SOLICITADOS);
                break;
            case APROBAR:
                if (entregable.getEstado() != Entregable.Estado.EN_REVISION) {
                    throw new RuntimeException("Solo se puede aprobar un entregable en revisión");
                }
                entregable.setEstado(Entregable.Estado.APROBADO);
                break;
            case RECHAZAR:
                if (entregable.getEstado() != Entregable.Estado.EN_REVISION) {
                    throw new RuntimeException("Solo se puede rechazar un entregable en revisión");
                }
                entregable.setEstado(Entregable.Estado.RECHAZADO);
                break;
        }

        RevisionEntregable revision = new RevisionEntregable();
        revision.setVersion(entregable.getVersion());
        revision.setAccion(accion);
        revision.setComentario(comentario);
        revision.setUsuario(usuarioActual());
        revision.setFecha(LocalDateTime.now());
        entregable.addRevision(revision);
        entregable.setUpdatedAt(LocalDateTime.now());

        entregable = entregableRepository.save(entregable);
        auditoriaService.registrar("REVISION", "ENTREGABLE", id,
                "Acción: " + accion + " - v" + entregable.getVersion() + " - " + entregable.getNombreArchivo());
        return convertToDTO(entregable);
    }

    public Resource descargar(Long id, Integer version) {
        Entregable entregable = getEntregableEntityById(id);
        if (version != null) {
            EntregableVersion v = versionRepository.findByEntregableIdAndVersion(id, version)
                    .orElseThrow(() -> new RuntimeException("Versión no encontrada"));
            return fileStorageService.load(v.getArchivoUrl());
        }
        return fileStorageService.load(entregable.getArchivoUrl());
    }

    @Transactional
    public void eliminar(Long id) {
        Entregable entregable = getEntregableEntityById(id);
        entregable.getVersiones().forEach(v -> fileStorageService.delete(v.getArchivoUrl()));
        String nombre = entregable.getNombreArchivo();
        entregableRepository.delete(entregable);
        auditoriaService.registrar("ELIMINAR", "ENTREGABLE", id, "Entregable: " + nombre);
    }

    public Entregable getEntregableEntityById(Long id) {
        return entregableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entregable no encontrado"));
    }

    private Usuario usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
            return usuarioRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }
        return null;
    }

    private EntregableDTO convertToDTO(Entregable e) {
        EntregableDTO dto = new EntregableDTO();
        dto.setId(e.getId());
        dto.setTareaId(e.getTarea().getId());
        dto.setTareaNombre(e.getTarea().getNombre());
        dto.setArchivoUrl(e.getArchivoUrl());
        dto.setNombreArchivo(e.getNombreArchivo());
        dto.setVersion(e.getVersion());
        dto.setEstado(e.getEstado());
        dto.setComentario(e.getComentario());
        dto.setSubidoPorNombre(e.getSubidoPor() != null ? e.getSubidoPor().getNombre() : null);
        dto.setFechaEntrega(e.getFechaEntrega());
        dto.setCreatedAt(e.getCreatedAt());
        dto.setUpdatedAt(e.getUpdatedAt());
        dto.setVersiones(e.getVersiones().stream().map(v -> new EntregableVersionDTO(
                v.getId(), v.getVersion(), v.getArchivoUrl(), v.getNombreArchivo(),
                v.getComentario(), v.getSubidoPor() != null ? v.getSubidoPor().getNombre() : null, v.getFecha()
        )).collect(Collectors.toList()));
        dto.setRevisiones(e.getRevisiones().stream().map(r -> new RevisionEntregableDTO(
                r.getId(), r.getVersion(), r.getAccion().name(), r.getComentario(),
                r.getUsuario() != null ? r.getUsuario().getNombre() : null, r.getFecha()
        )).collect(Collectors.toList()));
        return dto;
    }
}