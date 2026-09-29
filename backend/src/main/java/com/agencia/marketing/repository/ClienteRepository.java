package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findByEstado(Cliente.Estado estado);
    List<Cliente> findByOrganizacionIdOrderByNombreEmpresa(Long organizacionId);
    List<Cliente> findByOrganizacionIdAndEstadoOrderByNombreEmpresa(Long organizacionId, Cliente.Estado estado);
    List<Cliente> findByOrganizacionIdAndEstadoAndNombreEmpresaContainingIgnoreCase(Long organizacionId, Cliente.Estado estado, String nombre);
    long countByOrganizacionId(Long organizacionId);
}
