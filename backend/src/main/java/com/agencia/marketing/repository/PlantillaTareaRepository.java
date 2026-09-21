package com.agencia.marketing.repository;

import com.agencia.marketing.entity.PlantillaTarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlantillaTareaRepository extends JpaRepository<PlantillaTarea, Long> {
    List<PlantillaTarea> findByPlantillaIdOrderByOrdenAsc(Long plantillaId);
}