package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Contrato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContratoRepository extends JpaRepository<Contrato, Long> {

    List<Contrato> findByProyectoIdOrderByIdDesc(Long proyectoId);

    List<Contrato> findByClienteIdOrderByIdDesc(Long clienteId);

    List<Contrato> findByEstadoOrderByIdDesc(Contrato.Estado estado);

    long countByEstado(Contrato.Estado estado);

    boolean existsByNumero(String numero);

    long countByClienteIdAndEstado(Long clienteId, Contrato.Estado estado);

    @Query("SELECT COALESCE(SUM(CASE WHEN c.estado IN ('ACTIVO','COMPLETADO') THEN c.monto ELSE 0 END), 0) FROM Contrato c")
    Double sumMontoActivosCompletados();

    @Query("SELECT COALESCE(SUM(CASE WHEN c.estado IN ('ACTIVO','COMPLETADO') THEN c.monto ELSE 0 END), 0) FROM Contrato c WHERE c.proyecto.id = :proyectoId")
    Double sumMontoActivosCompletadosByProyectoId(Long proyectoId);
}
