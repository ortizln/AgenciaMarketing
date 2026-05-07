package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Abono;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AbonoRepository extends JpaRepository<Abono, Long> {
    List<Abono> findByPagoId(Long pagoId);
    void deleteByPagoId(Long pagoId);
}
