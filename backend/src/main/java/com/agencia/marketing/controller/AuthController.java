package com.agencia.marketing.controller;

import com.agencia.marketing.dto.AuthRequest;
import com.agencia.marketing.dto.AuthResponse;
import com.agencia.marketing.dto.UsuarioDTO;
import com.agencia.marketing.security.JwtTokenProvider;
import com.agencia.marketing.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UsuarioService usuarioService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String token = jwtTokenProvider.generateToken(authentication);
        UsuarioDTO usuario = usuarioService.getUsuarioById(
                usuarioService.getAllUsuarios().stream()
                        .filter(u -> u.getEmail().equals(request.getEmail()))
                        .findFirst()
                        .orElseThrow()
                        .getId()
        );

        return ResponseEntity.ok(new AuthResponse(token, usuario.getNombre(), usuario.getRol().name()));
    }

    @PostMapping("/register")
    public ResponseEntity<UsuarioDTO> register(@RequestBody UsuarioDTO usuarioDTO) {
        return ResponseEntity.ok(usuarioService.createUsuario(usuarioDTO));
    }
}
