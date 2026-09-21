package com.agencia.marketing.service;

import com.agencia.marketing.dto.TareaDTO;
import com.agencia.marketing.entity.Tarea;
import com.agencia.marketing.repository.TareaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TareaService {

    @Autowired
    private TareaRepository tareaRepository;

    @Autowired
    private ProyectoService proyectoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AuditoriaService auditoriaService;

    public List<TareaDTO> getAllTareas() {
        return tareaRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public TareaDTO getTareaById(Long id) {
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));
        return convertToDTO(tarea);
    }

    @Transactional
    public TareaDTO createTarea(TareaDTO tareaDTO) {
        Tarea tarea = convertToEntity(tareaDTO);
        tarea = tareaRepository.save(tarea);
        auditoriaService.registrar("CREAR", "TAREA", tarea.getId(), "Tarea: " + tarea.getNombre());
        return convertToDTO(tarea);
    }

    @Transactional
    public TareaDTO updateTarea(Long id, TareaDTO tareaDTO) {
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));
        tarea.setNombre(tareaDTO.getNombre());
        tarea.setDescripcion(tareaDTO.getDescripcion());
        tarea.setFechaLimite(tareaDTO.getFechaLimite());
        tarea.setEstado(tareaDTO.getEstado());
        tarea.setValorEconomico(tareaDTO.getValorEconomico());
        tarea.setProyecto(proyectoService.getProyectoEntityById(tareaDTO.getProyectoId()));
        tarea.setAsignadoA(usuarioService.getUsuarioEntityById(tareaDTO.getAsignadoAId()));
        tarea = tareaRepository.save(tarea);
        auditoriaService.registrar("ACTUALIZAR", "TAREA", id, "Tarea: " + tarea.getNombre());
        return convertToDTO(tarea);
    }

    @Transactional
    public void deleteTarea(Long id) {
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));
        tareaRepository.delete(tarea);
        auditoriaService.registrar("ELIMINAR", "TAREA", id, "Tarea: " + tarea.getNombre());
    }

    public List<TareaDTO> getTareasByProyecto(Long proyectoId) {
        return tareaRepository.findByProyectoId(proyectoId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TareaDTO> getTareasByUsuario(Long usuarioId) {
        return tareaRepository.findByAsignadoAId(usuarioId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TareaDTO> getTareasByUsuarioAndEstado(Long usuarioId, Tarea.Estado estado) {
        return tareaRepository.findByAsignadoAIdAndEstado(usuarioId, estado).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Tarea getTareaEntityById(Long id) {
        return tareaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));
    }

    private TareaDTO convertToDTO(Tarea tarea) {
        return new TareaDTO(
                tarea.getId(),
                tarea.getNombre(),
                tarea.getDescripcion(),
                tarea.getFechaLimite(),
                tarea.getEstado(),
                tarea.getValorEconomico(),
                tarea.getProyecto().getId(),
                tarea.getProyecto().getNombre(),
                tarea.getAsignadoA().getId(),
                tarea.getAsignadoA().getNombre()
        );
    }

    private Tarea convertToEntity(TareaDTO tareaDTO) {
        Tarea tarea = new Tarea();
        tarea.setNombre(tareaDTO.getNombre());
        tarea.setDescripcion(tareaDTO.getDescripcion());
        tarea.setFechaLimite(tareaDTO.getFechaLimite());
        tarea.setEstado(tareaDTO.getEstado() != null ? tareaDTO.getEstado() : Tarea.Estado.PENDIENTE);
        tarea.setValorEconomico(tareaDTO.getValorEconomico() != null ? tareaDTO.getValorEconomico() : 0.0);
        tarea.setProyecto(proyectoService.getProyectoEntityById(tareaDTO.getProyectoId()));
        tarea.setAsignadoA(usuarioService.getUsuarioEntityById(tareaDTO.getAsignadoAId()));
        return tarea;
    }
}
