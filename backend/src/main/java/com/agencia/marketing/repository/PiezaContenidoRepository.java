package com.agencia.marketing.repository;

import com.agencia.marketing.entity.PiezaContenido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PiezaContenidoRepository extends JpaRepository<PiezaContenido, Long> {

    List<PiezaContenido> findByPublicacionIdOrderByVersionDesc(Long publicacionId);

    long countByPublicacionId(Long publicacionId);

    Optional<PiezaContenido> findFirstByPublicacionIdOrderByVersionDesc(Long publicacionId);

    boolean existsByPublicacionId(Long publicacionId);
}