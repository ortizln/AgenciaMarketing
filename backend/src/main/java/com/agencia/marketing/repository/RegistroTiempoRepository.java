package com.agencia.marketing.repository;

import com.agencia.marketing.entity.RegistroTiempo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RegistroTiempoRepository extends JpaRepository<RegistroTiempo, Long> {

    Optional<RegistroTiempo> findFirstByUsuarioIdAndEstadoOrderByInicioDesc(Long usuarioId, RegistroTiempo.Estado estado);

    boolean existsByUsuarioIdAndEstado(Long usuarioId, RegistroTiempo.Estado estado);

    boolean existsByUsuarioIdAndEstadoAndTareaId(Long usuarioId, RegistroTiempo.Estado estado, Long tareaId);

    List<RegistroTiempo> findByUsuarioIdOrderByInicioDesc(Long usuarioId);

    List<RegistroTiempo> findByTareaIdOrderByInicioDesc(Long tareaId);

    long countByUsuarioId(Long usuarioId);

    long countByTareaId(Long tareaId);

    long countByUsuarioIdAndEstado(Long usuarioId, RegistroTiempo.Estado estado);

    List<RegistroTiempo> findByUsuarioIdAndInicioBetweenOrderByInicioDesc(Long usuarioId, LocalDateTime desde, LocalDateTime hasta);

    List<RegistroTiempo> findByInicioBetweenOrderByInicioDesc(LocalDateTime desde, LocalDateTime hasta);
}
