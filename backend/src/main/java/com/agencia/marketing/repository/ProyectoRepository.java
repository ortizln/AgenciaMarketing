package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {
    List<Proyecto> findByEstado(Proyecto.Estado estado);
    List<Proyecto> findByClienteId(Long clienteId);
    List<Proyecto> findByManagerId(Long managerId);
    long countByEstado(Proyecto.Estado estado);
}
