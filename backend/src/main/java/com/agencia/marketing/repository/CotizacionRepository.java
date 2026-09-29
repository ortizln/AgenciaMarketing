package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Cotizacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {

    List<Cotizacion> findByProyectoIdOrderByFechaEmisionDesc(Long proyectoId);

    List<Cotizacion> findByClienteIdOrderByFechaEmisionDesc(Long clienteId);

    List<Cotizacion> findByEstadoOrderByFechaEmisionDesc(Cotizacion.Estado estado);

    long countByEstado(Cotizacion.Estado estado);

    List<Cotizacion> findByEstadoAndProyectoId(Cotizacion.Estado estado, Long proyectoId);

    boolean existsByNumero(String numero);

    long countByClienteId(Long clienteId);

    @Query("SELECT COALESCE(SUM(CASE WHEN c.estado IN ('ACEPTADA') THEN c.total ELSE 0 END), 0) FROM Cotizacion c")
    Double sumTotalAceptadas();

    @Query("SELECT COALESCE(SUM(CASE WHEN c.estado IN ('ACEPTADA') THEN c.total ELSE 0 END), 0) FROM Cotizacion c WHERE c.proyecto.id = :proyectoId")
    Double sumTotalAceptadasByProyectoId(@Param("proyectoId") Long proyectoId);
}
