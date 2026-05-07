package com.agencia.marketing.repository;

import com.agencia.marketing.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    List<Usuario> findByEstado(Usuario.Estado estado);
    List<Usuario> findByRol(Usuario.Rol rol);
}
