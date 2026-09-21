package com.agencia.marketing.repository;

import com.agencia.marketing.entity.PlantillaProyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlantillaProyectoRepository extends JpaRepository<PlantillaProyecto, Long> {
    List<PlantillaProyecto> findByActivoTrue();
    boolean existsByNombreIgnoreCase(String nombre);
}