package com.agencia.marketing.repository;

import com.agencia.marketing.entity.RevisionContenido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RevisionContenidoRepository extends JpaRepository<RevisionContenido, Long> {

    List<RevisionContenido> findByPiezaIdOrderByFechaDesc(Long piezaId);

    long countByPiezaId(Long piezaId);

    long countByPiezaIdAndEstado(Long piezaId, RevisionContenido.Estado estado);

    long countByEstado(RevisionContenido.Estado estado);
}