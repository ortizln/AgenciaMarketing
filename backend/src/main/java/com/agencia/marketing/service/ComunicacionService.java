package com.agencia.marketing.service;

import com.agencia.marketing.dto.ComunicacionDTO;
import com.agencia.marketing.entity.Comunicacion;
import com.agencia.marketing.repository.ComunicacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ComunicacionService {

    @Autowired
    private ComunicacionRepository comunicacionRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private TareaService tareaService;

    @Autowired
    private ProyectoService proyectoService;

    public List<ComunicacionDTO> getAllComunicaciones() {
        return comunicacionRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ComunicacionDTO getComunicacionById(Long id) {
        Comunicacion comunicacion = comunicacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comunicación no encontrada"));
        return convertToDTO(comunicacion);
    }

    @Transactional
    public ComunicacionDTO createComunicacion(ComunicacionDTO comunicacionDTO) {
        Comunicacion comunicacion = convertToEntity(comunicacionDTO);
        comunicacion = comunicacionRepository.save(comunicacion);
        return convertToDTO(comunicacion);
    }

    @Transactional
    public void deleteComunicacion(Long id) {
        Comunicacion comunicacion = comunicacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comunicación no encontrada"));
        comunicacionRepository.delete(comunicacion);
    }

    public List<ComunicacionDTO> getComunicacionesByTarea(Long tareaId) {
        return comunicacionRepository.findByTareaId(tareaId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ComunicacionDTO> getComunicacionesByProyecto(Long proyectoId) {
        return comunicacionRepository.findByProyectoId(proyectoId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ComunicacionDTO convertToDTO(Comunicacion comunicacion) {
        return new ComunicacionDTO(
                comunicacion.getId(),
                comunicacion.getTipo(),
                comunicacion.getContenido(),
                comunicacion.getTarea() != null ? comunicacion.getTarea().getId() : null,
                comunicacion.getProyecto() != null ? comunicacion.getProyecto().getId() : null,
                comunicacion.getUsuario().getId(),
                comunicacion.getUsuario().getNombre(),
                comunicacion.getFecha()
        );
    }

    private Comunicacion convertToEntity(ComunicacionDTO comunicacionDTO) {
        Comunicacion comunicacion = new Comunicacion();
        comunicacion.setTipo(comunicacionDTO.getTipo());
        comunicacion.setContenido(comunicacionDTO.getContenido());
        comunicacion.setUsuario(usuarioService.getUsuarioEntityById(comunicacionDTO.getUsuarioId()));
        if (comunicacionDTO.getTareaId() != null) {
            comunicacion.setTarea(tareaService.getTareaEntityById(comunicacionDTO.getTareaId()));
        }
        if (comunicacionDTO.getProyectoId() != null) {
            comunicacion.setProyecto(proyectoService.getProyectoEntityById(comunicacionDTO.getProyectoId()));
        }
        return comunicacion;
    }
}
