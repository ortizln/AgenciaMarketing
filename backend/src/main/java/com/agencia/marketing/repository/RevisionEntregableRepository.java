package com.agencia.marketing.repository;

import com.agencia.marketing.entity.RevisionEntregable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RevisionEntregableRepository extends JpaRepository<RevisionEntregable, Long> {

    List<RevisionEntregable> findByEntregableIdOrderByFechaDesc(Long entregableId);
}