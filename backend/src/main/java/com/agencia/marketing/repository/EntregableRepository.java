package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Entregable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EntregableRepository extends JpaRepository<Entregable, Long> {
    List<Entregable> findByTareaId(Long tareaId);
}
