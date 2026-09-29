package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Gasto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface GastoRepository extends JpaRepository<Gasto, Long> {
    List<Gasto> findByProyectoIdOrderByFechaDesc(Long proyectoId);
    List<Gasto> findByCategoriaOrderByFechaDesc(Gasto.Categoria categoria);
    List<Gasto> findByFechaBetweenOrderByFechaDesc(LocalDate inicio, LocalDate fin);
    List<Gasto> findByUsuarioId(Long usuarioId);
    long countByCategoria(Gasto.Categoria categoria);

    @Query("SELECT COALESCE(SUM(g.monto), 0) FROM Gasto g WHERE g.proyecto.id = :proyectoId")
    Double totalPorProyecto(@Param("proyectoId") Long proyectoId);

    @Query("SELECT COALESCE(SUM(g.monto), 0) FROM Gasto g WHERE g.fecha BETWEEN :inicio AND :fin")
    Double totalPorFechaBetween(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    @Query("SELECT COALESCE(SUM(g.monto), 0) FROM Gasto g WHERE g.categoria = :categoria AND g.fecha BETWEEN :inicio AND :fin")
    Double totalPorCategoriaAndFechaBetween(@Param("categoria") Gasto.Categoria categoria,
                                            @Param("inicio") LocalDate inicio,
                                            @Param("fin") LocalDate fin);

    @Query("SELECT COALESCE(SUM(g.monto), 0) FROM Gasto g WHERE g.agencia.id = :agenciaId AND g.proyecto IS NULL")
    Double totalPorAgenciaAndProyectoIsNull(@Param("agenciaId") Long agenciaId);

    @Query("SELECT COALESCE(SUM(g.monto), 0) FROM Gasto g WHERE g.proyecto.id = :proyectoId AND g.fecha BETWEEN :inicio AND :fin")
    Double totalPorProyectoAndFechaBetween(@Param("proyectoId") Long proyectoId,
                                           @Param("inicio") LocalDate inicio,
                                           @Param("fin") LocalDate fin);

    @Query("SELECT COALESCE(SUM(g.monto), 0) FROM Gasto g WHERE g.proyecto IS NOT NULL AND g.proyecto.cliente.id = :clienteId")
    Double totalGastosPorCliente(@Param("clienteId") Long clienteId);
}