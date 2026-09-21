package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Entregable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntregableRepository extends JpaRepository<Entregable, Long> {

    List<Entregable> findByTareaId(Long tareaId);
}