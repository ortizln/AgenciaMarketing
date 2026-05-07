package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Comunicacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ComunicacionRepository extends JpaRepository<Comunicacion, Long> {
    List<Comunicacion> findByTareaId(Long tareaId);
    List<Comunicacion> findByProyectoId(Long proyectoId);
    List<Comunicacion> findByUsuarioId(Long usuarioId);
}
