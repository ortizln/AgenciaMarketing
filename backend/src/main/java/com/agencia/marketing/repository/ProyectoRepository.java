package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Cliente;
import com.agencia.marketing.entity.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Collection;
import java.util.List;

@Repository
public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {
    List<Proyecto> findByEstado(Proyecto.Estado estado);
    List<Proyecto> findByClienteId(Long clienteId);
    List<Proyecto> findByManagerId(Long managerId);
    long countByEstado(Proyecto.Estado estado);
    List<Proyecto> findByOrganizacionIdOrderByFechaInicioDesc(Long organizacionId);
    List<Proyecto> findByOrganizacionIdAndEstadoInOrderByFechaInicioDesc(Long organizacionId, Collection<Proyecto.Estado> estados);
    List<Proyecto> findByOrganizacionIdAndEstado(Long organizacionId, Proyecto.Estado estado);
    List<Proyecto> findByOrganizacionIdAndClienteEstado(Long organizacionId, Cliente.Estado estado);
    long countByOrganizacionId(Long organizacionId);
    long countByOrganizacionIdAndEstado(Long organizacionId, Proyecto.Estado estado);
}
