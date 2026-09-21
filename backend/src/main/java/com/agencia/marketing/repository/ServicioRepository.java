package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Long> {
    List<Servicio> findByActivoTrue();
    long countByActivoTrue();
    boolean existsByNombreIgnoreCase(String nombre);
}