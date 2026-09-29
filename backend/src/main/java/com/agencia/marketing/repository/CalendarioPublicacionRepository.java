package com.agencia.marketing.repository;

import com.agencia.marketing.entity.CalendarioPublicacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CalendarioPublicacionRepository extends JpaRepository<CalendarioPublicacion, Long> {

    List<CalendarioPublicacion> findByProyectoIdOrderByFechaPublicacionAsc(Long proyectoId);

    List<CalendarioPublicacion> findByFechaPublicacionBetweenOrderByFechaPublicacionAsc(LocalDate desde, LocalDate hasta);

    List<CalendarioPublicacion> findByEstadoOrderByFechaPublicacionAsc(CalendarioPublicacion.Estado estado);

    List<CalendarioPublicacion> findByAsignadoAIdOrderByFechaPublicacionDesc(Long asignadoAId);

    long countByEstado(CalendarioPublicacion.Estado estado);

    long countByProyectoId(Long proyectoId);

    long countByEstadoAndProyectoId(CalendarioPublicacion.Estado estado, Long proyectoId);

    List<CalendarioPublicacion> findByProyecto_ClienteIdOrderByFechaPublicacionAsc(Long clienteId);
}