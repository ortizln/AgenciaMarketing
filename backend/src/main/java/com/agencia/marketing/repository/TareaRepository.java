package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TareaRepository extends JpaRepository<Tarea, Long> {
    List<Tarea> findByEstado(Tarea.Estado estado);
    List<Tarea> findByProyectoId(Long proyectoId);
    List<Tarea> findByAsignadoAId(Long usuarioId);
    List<Tarea> findByAsignadoAIdAndEstado(Long usuarioId, Tarea.Estado estado);
    long countByEstado(Tarea.Estado estado);
}
