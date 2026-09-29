package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Entregable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EntregableRepository extends JpaRepository<Entregable, Long> {

    List<Entregable> findByTareaId(Long tareaId);

    @Query("SELECT e FROM Entregable e WHERE e.tarea.proyecto.cliente.id = :clienteId")
    List<Entregable> findByClienteId(@Param("clienteId") Long clienteId);
}