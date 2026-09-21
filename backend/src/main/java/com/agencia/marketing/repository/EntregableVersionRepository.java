package com.agencia.marketing.repository;

import com.agencia.marketing.entity.EntregableVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EntregableVersionRepository extends JpaRepository<EntregableVersion, Long> {

    List<EntregableVersion> findByEntregableIdOrderByVersionAsc(Long entregableId);

    Optional<EntregableVersion> findByEntregableIdAndVersion(Long entregableId, Integer version);
}