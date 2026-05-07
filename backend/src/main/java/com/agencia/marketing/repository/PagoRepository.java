package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByClienteId(Long clienteId);
    List<Pago> findByEmpleadoId(Long empleadoId);
    List<Pago> findByProyectoId(Long proyectoId);
    List<Pago> findByTipoMovimiento(Pago.TipoMovimiento tipoMovimiento);
    List<Pago> findByEstado(Pago.Estado estado);
    long countByEstado(Pago.Estado estado);
}
