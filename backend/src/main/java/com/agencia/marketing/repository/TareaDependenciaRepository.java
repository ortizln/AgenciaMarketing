package com.agencia.marketing.repository;

import com.agencia.marketing.entity.TareaDependencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TareaDependenciaRepository extends JpaRepository<TareaDependencia, Long> {

    List<TareaDependencia> findByTareaIdOrderByIdAsc(Long tareaId);

    List<TareaDependencia> findByTareaDependienteIdOrderByIdAsc(Long tareaDependienteId);

    boolean existsByTareaIdAndTareaDependienteId(Long tareaId, Long tareaDependienteId);

    long countByTareaId(Long tareaId);

    long countByTareaDependienteId(Long tareaDependienteId);
}