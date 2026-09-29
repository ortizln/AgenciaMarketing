package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Prospecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ProspectoRepository extends JpaRepository<Prospecto, Long> {

    List<Prospecto> findByEstadoOrderByFechaCreacionDesc(Prospecto.Estado estado);

    List<Prospecto> findByAsignadoAIdOrderByFechaCreacionDesc(Long asignadoAId);

    long countByEstado(Prospecto.Estado estado);

    long countByAsignadoAId(Long asignadoAId);

    List<Prospecto> findByEstadoInAndAsignadoAId(List<Prospecto.Estado> estados, Long asignadoAId);

    List<Prospecto> findByFechaProximoContactoLessThanEqualAndEstado(LocalDate fecha, Prospecto.Estado estado);

    List<Prospecto> findByFechaProximoContactoLessThanEqualAndEstadoIn(LocalDate fecha, List<Prospecto.Estado> estados);
}
