package com.agencia.marketing.repository;

import com.agencia.marketing.entity.DetalleCotizacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface DetalleCotizacionRepository extends JpaRepository<DetalleCotizacion, Long> {

    List<DetalleCotizacion> findByCotizacionIdOrderByIdAsc(Long cotizacionId);

    @Modifying
    @Transactional
    @Query("DELETE FROM DetalleCotizacion d WHERE d.cotizacion.id = :cotizacionId")
    void deleteByCotizacionId(@Param("cotizacionId") Long cotizacionId);
}
