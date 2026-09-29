package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface TareaRepository extends JpaRepository<Tarea, Long> {
    List<Tarea> findByEstado(Tarea.Estado estado);
    List<Tarea> findByProyectoId(Long proyectoId);
    List<Tarea> findByAsignadoAId(Long usuarioId);
    List<Tarea> findByAsignadoAIdAndEstado(Long usuarioId, Tarea.Estado estado);
    long countByEstado(Tarea.Estado estado);

    @Query("SELECT COUNT(t) FROM Tarea t WHERE t.proyecto.cliente.id = :clienteId AND t.estado IN :estados")
    long countByClienteIdAndEstadoIn(@Param("clienteId") Long clienteId,
                                     @Param("estados") Collection<Tarea.Estado> estados);
}