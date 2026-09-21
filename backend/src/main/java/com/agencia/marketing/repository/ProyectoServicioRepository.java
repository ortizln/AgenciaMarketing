package com.agencia.marketing.repository;

import com.agencia.marketing.entity.ProyectoServicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProyectoServicioRepository extends JpaRepository<ProyectoServicio, Long> {
    List<ProyectoServicio> findByProyectoId(Long proyectoId);
    Optional<ProyectoServicio> findByProyectoIdAndServicioId(Long proyectoId, Long servicioId);
    void deleteByProyectoId(Long proyectoId);
    long countByProyectoId(Long proyectoId);
}