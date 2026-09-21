package com.agencia.marketing.config;

import com.agencia.marketing.entity.Usuario;
import com.agencia.marketing.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (usuarioRepository.findByEmail("admin@agencia.com").isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNombre("Administrador");
            admin.setEmail("admin@agencia.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRol(Usuario.Rol.ADMIN);
            admin.setTipoPago(Usuario.TipoPago.FIJO);
            admin.setEstado(Usuario.Estado.ACTIVO);
            usuarioRepository.save(admin);
            System.out.println("[DataInitializer] Usuario admin creado: admin@agencia.com");
        }
    }
}