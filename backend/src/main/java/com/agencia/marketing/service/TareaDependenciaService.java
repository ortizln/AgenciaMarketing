package com.agencia.marketing.service;

import com.agencia.marketing.dto.TareaDependenciaDTO;
import com.agencia.marketing.entity.Tarea;
import com.agencia.marketing.entity.TareaDependencia;
import com.agencia.marketing.repository.TareaDependenciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TareaDependenciaService {

    @Autowired
    private TareaDependenciaRepository tareaDependenciaRepository;

    @Autowired
    private TareaService tareaService;

    @Autowired
    private AuditoriaService auditoriaService;

    @Transactional
    public TareaDependenciaDTO agregarDependencia(Long tareaId, Long tareaDependienteId) {
        if (tareaId.equals(tareaDependienteId)) {
            throw new RuntimeException("Una tarea no puede depender de sí misma");
        }
        Tarea tarea = tareaService.getTareaEntityById(tareaId);
        Tarea tareaDependiente = tareaService.getTareaEntityById(tareaDependienteId);
        if (tareaDependenciaRepository.existsByTareaIdAndTareaDependienteId(tareaId, tareaDependienteId)) {
            throw new RuntimeException("La dependencia ya existe");
        }

        TareaDependencia dependencia = new TareaDependencia();
        dependencia.setTarea(tarea);
        dependencia.setTareaDependiente(tareaDependiente);
        dependencia = tareaDependenciaRepository.save(dependencia);

        auditoriaService.registrar("AGREGAR_DEPENDENCIA", "TAREA_DEPENDENCIA", dependencia.getId(),
                "Tarea: " + tarea.getNombre() + " depende de: " + tareaDependiente.getNombre());
        return convertToDTO(dependencia);
    }

    public List<TareaDependenciaDTO> listarDependenciasDe(Long tareaId) {
        return tareaDependenciaRepository.findByTareaIdOrderByIdAsc(tareaId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TareaDependenciaDTO> listarDependientesDe(Long tareaDependienteId) {
        return tareaDependenciaRepository.findByTareaDependienteIdOrderByIdAsc(tareaDependienteId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void eliminarDependencia(Long id) {
        TareaDependencia dependencia = tareaDependenciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dependencia no encontrada"));
        tareaDependenciaRepository.delete(dependencia);
        auditoriaService.registrar("ELIMINAR_DEPENDENCIA", "TAREA_DEPENDENCIA", id,
                "Tarea: " + dependencia.getTarea().getNombre()
                        + " ya no depende de: " + dependencia.getTareaDependiente().getNombre());
    }

    public boolean tieneDependenciasPendientes(Long tareaId) {
        return tareaDependenciaRepository.findByTareaIdOrderByIdAsc(tareaId).stream()
                .anyMatch(d -> d.getTareaDependiente().getEstado() != Tarea.Estado.ENTREGADO
                        && d.getTareaDependiente().getEstado() != Tarea.Estado.APROBADO);
    }

    private TareaDependenciaDTO convertToDTO(TareaDependencia d) {
        TareaDependenciaDTO dto = new TareaDependenciaDTO();
        dto.setId(d.getId());
        dto.setTareaId(d.getTarea().getId());
        dto.setTareaNombre(d.getTarea().getNombre());
        dto.setTareaDependienteId(d.getTareaDependiente().getId());
        dto.setTareaDependienteNombre(d.getTareaDependiente().getNombre());
        return dto;
    }
}