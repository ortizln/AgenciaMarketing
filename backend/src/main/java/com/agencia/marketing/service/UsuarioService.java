package com.agencia.marketing.service;

import com.agencia.marketing.dto.UsuarioDTO;
import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuditoriaService auditoriaService;

    public List<UsuarioDTO> getAllUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public UsuarioDTO getUsuarioById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return convertToDTO(usuario);
    }

    @Transactional
    public UsuarioDTO createUsuario(UsuarioDTO usuarioDTO) {
        Usuario usuario = convertToEntity(usuarioDTO);
        usuario.setPassword(passwordEncoder.encode(usuarioDTO.getPassword()));
        usuario = usuarioRepository.save(usuario);
        auditoriaService.registrar("CREAR", "USUARIO", usuario.getId(), "Usuario: " + usuario.getEmail());
        return convertToDTO(usuario);
    }

    @Transactional
    public UsuarioDTO updateUsuario(Long id, UsuarioDTO usuarioDTO) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        usuario.setNombre(usuarioDTO.getNombre());
        usuario.setEmail(usuarioDTO.getEmail());
        usuario.setRol(usuarioDTO.getRol());
        usuario.setTipoPago(usuarioDTO.getTipoPago());
        usuario.setSalarioFijo(usuarioDTO.getSalarioFijo());
        usuario.setEstado(usuarioDTO.getEstado());
        if (usuarioDTO.getPassword() != null && !usuarioDTO.getPassword().isEmpty()) {
            usuario.setPassword(passwordEncoder.encode(usuarioDTO.getPassword()));
        }
        usuario = usuarioRepository.save(usuario);
        auditoriaService.registrar("ACTUALIZAR", "USUARIO", id, "Usuario: " + usuario.getEmail());
        return convertToDTO(usuario);
    }

    @Transactional
    public void deleteUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        usuario.setEstado(Usuario.Estado.INACTIVO);
        usuarioRepository.save(usuario);
        auditoriaService.registrar("INACTIVAR", "USUARIO", id, "Usuario: " + usuario.getEmail());
    }

    public Usuario getUsuarioEntityById(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    private UsuarioDTO convertToDTO(Usuario usuario) {
        return new UsuarioDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol(),
                usuario.getTipoPago(),
                usuario.getSalarioFijo(),
                usuario.getEstado()
        );
    }

    private Usuario convertToEntity(UsuarioDTO usuarioDTO) {
        Usuario usuario = new Usuario();
        usuario.setNombre(usuarioDTO.getNombre());
        usuario.setEmail(usuarioDTO.getEmail());
        usuario.setRol(usuarioDTO.getRol());
        usuario.setTipoPago(usuarioDTO.getTipoPago());
        usuario.setSalarioFijo(usuarioDTO.getSalarioFijo());
        usuario.setEstado(usuarioDTO.getEstado() != null ? usuarioDTO.getEstado() : Usuario.Estado.ACTIVO);
        return usuario;
    }
}
