package com.agencia.marketing.service;

import com.agencia.marketing.dto.PlantillaProyectoDTO;
import com.agencia.marketing.dto.PlantillaTareaDTO;
import com.agencia.marketing.entity.PlantillaProyecto;
import com.agencia.marketing.entity.PlantillaTarea;
import com.agencia.marketing.repository.PlantillaProyectoRepository;
import com.agencia.marketing.repository.PlantillaTareaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlantillaService {

    @Autowired
    private PlantillaProyectoRepository plantillaProyectoRepository;

    @Autowired
    private PlantillaTareaRepository plantillaTareaRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    public List<PlantillaProyectoDTO> getAllPlantillas(Boolean activos) {
        List<PlantillaProyecto> plantillas = Boolean.TRUE.equals(activos)
                ? plantillaProyectoRepository.findByActivoTrue()
                : plantillaProyectoRepository.findAll();
        return plantillas.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public PlantillaProyectoDTO getPlantillaById(Long id) {
        PlantillaProyecto plantilla = plantillaProyectoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plantilla no encontrada"));
        return convertToDTO(plantilla);
    }

    @Transactional
    public PlantillaProyectoDTO createPlantilla(PlantillaProyectoDTO dto) {
        if (plantillaProyectoRepository.existsByNombreIgnoreCase(dto.getNombre())) {
            throw new IllegalArgumentException("Ya existe una plantilla con ese nombre");
        }
        PlantillaProyecto plantilla = new PlantillaProyecto();
        plantilla.setNombre(dto.getNombre());
        plantilla.setDescripcion(dto.getDescripcion());
        plantilla.setActivo(dto.getActivo() != null ? dto.getActivo() : true);
        for (PlantillaTareaDTO tareaDTO : dto.getTareas()) {
            plantilla.addTarea(convertTareaDTOtoEntity(tareaDTO));
        }
        plantilla = plantillaProyectoRepository.save(plantilla);
        auditoriaService.registrar("CREAR", "PLANTILLA", plantilla.getId(), "Plantilla: " + plantilla.getNombre());
        return convertToDTO(plantilla);
    }

    @Transactional
    public PlantillaProyectoDTO updatePlantilla(Long id, PlantillaProyectoDTO dto) {
        PlantillaProyecto plantilla = plantillaProyectoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plantilla no encontrada"));
        if (!plantilla.getNombre().equalsIgnoreCase(dto.getNombre())
                && plantillaProyectoRepository.existsByNombreIgnoreCase(dto.getNombre())) {
            throw new IllegalArgumentException("Ya existe una plantilla con ese nombre");
        }
        plantilla.setNombre(dto.getNombre());
        plantilla.setDescripcion(dto.getDescripcion());
        plantilla.setActivo(dto.getActivo() != null ? dto.getActivo() : plantilla.getActivo());

        plantilla.getTareas().clear();
        for (PlantillaTareaDTO tareaDTO : dto.getTareas()) {
            plantilla.addTarea(convertTareaDTOtoEntity(tareaDTO));
        }

        plantilla = plantillaProyectoRepository.save(plantilla);
        auditoriaService.registrar("ACTUALIZAR", "PLANTILLA", plantilla.getId(), "Plantilla: " + plantilla.getNombre());
        return convertToDTO(plantilla);
    }

    @Transactional
    public void toggleActivo(Long id) {
        PlantillaProyecto plantilla = plantillaProyectoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plantilla no encontrada"));
        plantilla.setActivo(!Boolean.TRUE.equals(plantilla.getActivo()));
        plantillaProyectoRepository.save(plantilla);
        auditoriaService.registrar(
                Boolean.TRUE.equals(plantilla.getActivo()) ? "ACTIVAR" : "INACTIVAR",
                "PLANTILLA", plantilla.getId(), "Plantilla: " + plantilla.getNombre());
    }

    public PlantillaProyecto getPlantillaEntityById(Long id) {
        return plantillaProyectoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plantilla no encontrada"));
    }

    public List<PlantillaTarea> getTareasEntity(Long plantillaId) {
        return plantillaTareaRepository.findByPlantillaIdOrderByOrdenAsc(plantillaId);
    }

    private PlantillaTarea convertTareaDTOtoEntity(PlantillaTareaDTO dto) {
        PlantillaTarea tarea = new PlantillaTarea();
        tarea.setNombre(dto.getNombre());
        tarea.setDescripcion(dto.getDescripcion());
        tarea.setOrden(dto.getOrden() != null ? dto.getOrden() : 0);
        tarea.setDiasDuracion(dto.getDiasDuracion() != null ? dto.getDiasDuracion() : 0);
        tarea.setValorEconomico(dto.getValorEconomico() != null ? dto.getValorEconomico() : 0.0);
        return tarea;
    }

    private PlantillaProyectoDTO convertToDTO(PlantillaProyecto plantilla) {
        List<PlantillaTareaDTO> tareasDTO = plantilla.getTareas().stream()
                .map(t -> new PlantillaTareaDTO(
                        t.getId(), t.getNombre(), t.getDescripcion(),
                        t.getOrden(), t.getDiasDuracion(), t.getValorEconomico()))
                .collect(Collectors.toList());
        return new PlantillaProyectoDTO(
                plantilla.getId(),
                plantilla.getNombre(),
                plantilla.getDescripcion(),
                plantilla.getActivo(),
                plantilla.getCreatedAt(),
                plantilla.getUpdatedAt(),
                tareasDTO
        );
    }
}