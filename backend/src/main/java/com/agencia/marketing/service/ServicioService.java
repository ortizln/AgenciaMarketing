package com.agencia.marketing.service;

import com.agencia.marketing.dto.ServicioDTO;
import com.agencia.marketing.entity.Servicio;
import com.agencia.marketing.repository.ServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServicioService {

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    public List<ServicioDTO> getAllServicios(Boolean activos) {
        List<Servicio> servicios = Boolean.TRUE.equals(activos)
                ? servicioRepository.findByActivoTrue()
                : servicioRepository.findAll();
        return servicios.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public ServicioDTO getServicioById(Long id) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));
        return convertToDTO(servicio);
    }

    @Transactional
    public ServicioDTO createServicio(ServicioDTO dto) {
        if (servicioRepository.existsByNombreIgnoreCase(dto.getNombre())) {
            throw new IllegalArgumentException("Ya existe un servicio con ese nombre");
        }
        Servicio servicio = convertToEntity(dto);
        servicio = servicioRepository.save(servicio);
        auditoriaService.registrar("CREAR", "SERVICIO", servicio.getId(), "Servicio: " + servicio.getNombre());
        return convertToDTO(servicio);
    }

    @Transactional
    public ServicioDTO updateServicio(Long id, ServicioDTO dto) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));
        if (!servicio.getNombre().equalsIgnoreCase(dto.getNombre())
                && servicioRepository.existsByNombreIgnoreCase(dto.getNombre())) {
            throw new IllegalArgumentException("Ya existe un servicio con ese nombre");
        }
        servicio.setNombre(dto.getNombre());
        servicio.setDescripcion(dto.getDescripcion());
        servicio.setPrecioBase(dto.getPrecioBase());
        servicio.setCostoEstimado(dto.getCostoEstimado());
        servicio.setHorasEstimadas(dto.getHorasEstimadas());
        servicio.setActivo(dto.getActivo() != null ? dto.getActivo() : servicio.getActivo());
        servicio = servicioRepository.save(servicio);
        auditoriaService.registrar("ACTUALIZAR", "SERVICIO", servicio.getId(), "Servicio: " + servicio.getNombre());
        return convertToDTO(servicio);
    }

    @Transactional
    public void toggleActivo(Long id) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));
        servicio.setActivo(!Boolean.TRUE.equals(servicio.getActivo()));
        servicioRepository.save(servicio);
        auditoriaService.registrar(
                Boolean.TRUE.equals(servicio.getActivo()) ? "ACTIVAR" : "INACTIVAR",
                "SERVICIO", servicio.getId(), "Servicio: " + servicio.getNombre());
    }

    public Servicio getServicioEntityById(Long id) {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));
    }

    private ServicioDTO convertToDTO(Servicio servicio) {
        return new ServicioDTO(
                servicio.getId(),
                servicio.getNombre(),
                servicio.getDescripcion(),
                servicio.getPrecioBase(),
                servicio.getCostoEstimado(),
                servicio.getHorasEstimadas(),
                servicio.getActivo(),
                servicio.getCreatedAt(),
                servicio.getUpdatedAt()
        );
    }

    private Servicio convertToEntity(ServicioDTO dto) {
        Servicio servicio = new Servicio();
        servicio.setNombre(dto.getNombre());
        servicio.setDescripcion(dto.getDescripcion());
        servicio.setPrecioBase(dto.getPrecioBase() != null ? dto.getPrecioBase() : 0.0);
        servicio.setCostoEstimado(dto.getCostoEstimado() != null ? dto.getCostoEstimado() : 0.0);
        servicio.setHorasEstimadas(dto.getHorasEstimadas() != null ? dto.getHorasEstimadas() : 0.0);
        servicio.setActivo(dto.getActivo() != null ? dto.getActivo() : true);
        return servicio;
    }
}