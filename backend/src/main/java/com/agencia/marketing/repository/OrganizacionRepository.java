package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Organizacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrganizacionRepository extends JpaRepository<Organizacion, Long> {
    List<Organizacion> findByActivoTrue();
    boolean existsByRuc(String ruc);
    List<Organizacion> findByNombreContainingIgnoreCase(String nombre);
}