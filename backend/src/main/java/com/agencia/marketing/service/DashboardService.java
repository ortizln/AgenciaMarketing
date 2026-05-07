package com.agencia.marketing.service;

import com.agencia.marketing.dto.DashboardDTO;
import com.agencia.marketing.entity.Pago;
import com.agencia.marketing.entity.Proyecto;
import com.agencia.marketing.entity.Tarea;
import com.agencia.marketing.repository.PagoRepository;
import com.agencia.marketing.repository.ProyectoRepository;
import com.agencia.marketing.repository.TareaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private TareaRepository tareaRepository;

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private PagoRepository pagoRepository;

    public DashboardDTO getDashboardData() {
        Long tareasPendientes = tareaRepository.countByEstado(Tarea.Estado.PENDIENTE);
        Long proyectosActivos = proyectoRepository.countByEstado(Proyecto.Estado.EN_PROGRESO);
        Long pagosPendientes = pagoRepository.countByEstado(Pago.Estado.PENDIENTE);

        List<Map<String, Object>> productividad = tareaRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        t -> t.getAsignadoA().getNombre(),
                        Collectors.summingInt(t -> t.getEstado() == Tarea.Estado.APROBADO ? 1 : 0)
                ))
                .entrySet().stream()
                .map(e -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("usuario", e.getKey());
                    map.put("tareasAprobadas", e.getValue());
                    return map;
                })
                .collect(Collectors.toList());

        return new DashboardDTO(tareasPendientes, proyectosActivos, pagosPendientes, productividad);
    }
}
