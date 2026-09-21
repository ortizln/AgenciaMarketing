package com.agencia.marketing.service;

import com.agencia.marketing.dto.ProyectoDTO;
import com.agencia.marketing.dto.ProyectoServicioDTO;
import com.agencia.marketing.dto.ServicioDTO;
import com.agencia.marketing.entity.ProyectoServicio;
import com.agencia.marketing.entity.Servicio;
import com.agencia.marketing.repository.ProyectoRepository;
import com.agencia.marketing.repository.ProyectoServicioRepository;
import com.agencia.marketing.repository.ServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProyectoServicioService {

    @Autowired
    private ProyectoServicioRepository proyectoServicioRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private ServicioService servicioService;

    public List<ProyectoServicioDTO> getServiciosByProyecto(Long proyectoId) {
        return proyectoServicioRepository.findByProyectoId(proyectoId).stream()
                .map(ProyectoServicioDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProyectoServicioDTO asignarServicio(ProyectoServicioDTO dto) {
        if (dto.getServicioId() == null) {
            throw new IllegalArgumentException("El servicio es obligatorio");
        }
        if (!proyectoRepository.existsById(dto.getProyectoId())) {
            throw new IllegalArgumentException("Proyecto no encontrado");
        }
        Servicio servicio = servicioService.getServicioEntityById(dto.getServicioId());
        if (proyectoServicioRepository.findByProyectoIdAndServicioId(dto.getProyectoId(), dto.getServicioId()).isPresent()) {
            throw new IllegalArgumentException("El servicio ya está asignado a este proyecto");
        }

        ProyectoServicio ps = new ProyectoServicio();
        ps.setProyecto(proyectoRepository.findById(dto.getProyectoId()).orElseThrow());
        ps.setServicio(servicio);
        ps.setPrecioAcordado(dto.getPrecioAcordado() != null ? dto.getPrecioAcordado() : servicio.getPrecioBase());
        ps.setCostoEstimado(dto.getCostoEstimado() != null ? dto.getCostoEstimado() : servicio.getCostoEstimado());
        ps.setHorasEstimadas(dto.getHorasEstimadas() != null ? dto.getHorasEstimadas() : servicio.getHorasEstimadas());
        ps.setObservaciones(dto.getObservaciones());
        ps = proyectoServicioRepository.save(ps);
        auditoriaService.registrar("ASIGNAR", "SERVICIO", ps.getId(),
                "Servicio " + servicio.getNombre() + " asignado a proyecto " + ps.getProyecto().getNombre());
        return ProyectoServicioDTO.fromEntity(ps);
    }

    @Transactional
    public ProyectoServicioDTO actualizarAsignacion(Long id, ProyectoServicioDTO dto) {
        ProyectoServicio ps = proyectoServicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asignación no encontrada"));
        ps.setPrecioAcordado(dto.getPrecioAcordado());
        ps.setCostoEstimado(dto.getCostoEstimado());
        ps.setHorasEstimadas(dto.getHorasEstimadas());
        ps.setObservaciones(dto.getObservaciones());
        ps = proyectoServicioRepository.save(ps);
        auditoriaService.registrar("ACTUALIZAR", "SERVICIO", ps.getId(),
                "Asignación de servicio " + ps.getServicio().getNombre());
        return ProyectoServicioDTO.fromEntity(ps);
    }

    @Transactional
    public void quitarServicio(Long id) {
        ProyectoServicio ps = proyectoServicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asignación no encontrada"));
        auditoriaService.registrar("QUITAR", "SERVICIO", ps.getId(),
                "Servicio " + ps.getServicio().getNombre() + " quitado de proyecto " + ps.getProyecto().getNombre());
        proyectoServicioRepository.delete(ps);
    }

    public ProyectoDTO getRentabilidadProyecto(Long proyectoId) {
        List<ProyectoServicio> items = proyectoServicioRepository.findByProyectoId(proyectoId);
        double totalAcordado = items.stream().mapToDouble(ProyectoServicio::getPrecioAcordado).sum();
        double totalCosto = items.stream()
                .map(ps -> ps.getCostoEstimado() != null ? ps.getCostoEstimado() : 0.0)
                .mapToDouble(Double::doubleValue).sum();
        double totalHoras = items.stream()
                .map(ps -> ps.getHorasEstimadas() != null ? ps.getHorasEstimadas() : 0.0)
                .mapToDouble(Double::doubleValue).sum();

        return proyectoRepository.findById(proyectoId)
                .map(p -> new ProyectoDTO(
                        p.getId(), p.getNombre(), p.getDescripcion(), p.getFechaInicio(),
                        p.getFechaFin(), p.getEstado(), p.getPorcentajeAvance(),
                        p.getCliente().getId(), p.getCliente().getNombreEmpresa(),
                        p.getManager().getId(), p.getManager().getNombre(),
                        items.size(), totalAcordado, totalCosto, totalHoras
                ))
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
    }
}