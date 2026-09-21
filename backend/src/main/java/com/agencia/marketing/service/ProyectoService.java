package com.agencia.marketing.service;

import com.agencia.marketing.dto.ProyectoDTO;
import com.agencia.marketing.entity.PlantillaTarea;
import com.agencia.marketing.entity.Proyecto;
import com.agencia.marketing.entity.Tarea;
import com.agencia.marketing.repository.ProyectoRepository;
import com.agencia.marketing.repository.TareaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProyectoService {

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PlantillaService plantillaService;

    @Autowired
    private TareaRepository tareaRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    public List<ProyectoDTO> getAllProyectos() {
        return proyectoRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ProyectoDTO getProyectoById(Long id) {
        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        return convertToDTO(proyecto);
    }

    @Transactional
    public ProyectoDTO createProyecto(ProyectoDTO proyectoDTO) {
        Proyecto proyecto = convertToEntity(proyectoDTO);
        proyecto = proyectoRepository.save(proyecto);
        auditoriaService.registrar("CREAR", "PROYECTO", proyecto.getId(), "Proyecto: " + proyecto.getNombre());
        if (proyectoDTO.getPlantillaId() != null) {
            generarTareasDesdePlantilla(proyecto, proyectoDTO.getPlantillaId());
        }
        return convertToDTO(proyecto);
    }

    private void generarTareasDesdePlantilla(Proyecto proyecto, Long plantillaId) {
        List<PlantillaTarea> plantillaTareas = plantillaService.getTareasEntity(plantillaId);
        LocalDate fechaInicio = proyecto.getFechaInicio();
        int diasAcumulados = 0;
        for (PlantillaTarea pt : plantillaTareas) {
            diasAcumulados += (pt.getDiasDuracion() != null ? pt.getDiasDuracion() : 0);
            Tarea tarea = new Tarea();
            tarea.setNombre(pt.getNombre());
            tarea.setDescripcion(pt.getDescripcion());
            tarea.setFechaLimite(fechaInicio.plusDays(diasAcumulados));
            tarea.setValorEconomico(pt.getValorEconomico() != null ? pt.getValorEconomico() : 0.0);
            tarea.setProyecto(proyecto);
            tarea.setAsignadoA(proyecto.getManager());
            tareaRepository.save(tarea);
            auditoriaService.registrar("CREAR", "TAREA", tarea.getId(),
                    "Tarea generada de plantilla: " + tarea.getNombre());
        }
    }

    @Transactional
    public ProyectoDTO updateProyecto(Long id, ProyectoDTO proyectoDTO) {
        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        proyecto.setNombre(proyectoDTO.getNombre());
        proyecto.setDescripcion(proyectoDTO.getDescripcion());
        proyecto.setFechaInicio(proyectoDTO.getFechaInicio());
        proyecto.setFechaFin(proyectoDTO.getFechaFin());
        proyecto.setEstado(proyectoDTO.getEstado());
        proyecto.setPorcentajeAvance(proyectoDTO.getPorcentajeAvance());
        proyecto.setCliente(clienteService.getClienteEntityById(proyectoDTO.getClienteId()));
        proyecto.setManager(usuarioService.getUsuarioEntityById(proyectoDTO.getManagerId()));
        proyecto = proyectoRepository.save(proyecto);
        auditoriaService.registrar("ACTUALIZAR", "PROYECTO", id, "Proyecto: " + proyecto.getNombre());
        return convertToDTO(proyecto);
    }

    @Transactional
    public void deleteProyecto(Long id) {
        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        proyectoRepository.delete(proyecto);
        auditoriaService.registrar("ELIMINAR", "PROYECTO", id, "Proyecto: " + proyecto.getNombre());
    }

    public Proyecto getProyectoEntityById(Long id) {
        return proyectoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
    }

    public List<ProyectoDTO> getProyectosByCliente(Long clienteId) {
        return proyectoRepository.findByClienteId(clienteId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ProyectoDTO convertToDTO(Proyecto proyecto) {
        return new ProyectoDTO(
                proyecto.getId(),
                proyecto.getNombre(),
                proyecto.getDescripcion(),
                proyecto.getFechaInicio(),
                proyecto.getFechaFin(),
                proyecto.getEstado(),
                proyecto.getPorcentajeAvance(),
                proyecto.getCliente().getId(),
                proyecto.getCliente().getNombreEmpresa(),
                proyecto.getManager().getId(),
                proyecto.getManager().getNombre()
        );
    }

    private Proyecto convertToEntity(ProyectoDTO proyectoDTO) {
        Proyecto proyecto = new Proyecto();
        proyecto.setNombre(proyectoDTO.getNombre());
        proyecto.setDescripcion(proyectoDTO.getDescripcion());
        proyecto.setFechaInicio(proyectoDTO.getFechaInicio());
        proyecto.setFechaFin(proyectoDTO.getFechaFin());
        proyecto.setEstado(proyectoDTO.getEstado() != null ? proyectoDTO.getEstado() : Proyecto.Estado.PENDIENTE);
        proyecto.setPorcentajeAvance(proyectoDTO.getPorcentajeAvance() != null ? proyectoDTO.getPorcentajeAvance() : 0);
        proyecto.setCliente(clienteService.getClienteEntityById(proyectoDTO.getClienteId()));
        proyecto.setManager(usuarioService.getUsuarioEntityById(proyectoDTO.getManagerId()));
        return proyecto;
    }
}
