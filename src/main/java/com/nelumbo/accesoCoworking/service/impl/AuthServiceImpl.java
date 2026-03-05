package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.dto.LoginRequest;
import com.nelumbo.accesoCoworking.dto.LoginResponse;
import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.repository.UsuarioRepository;
import com.nelumbo.accesoCoworking.security.JwtUtil;
import com.nelumbo.accesoCoworking.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;

    @Override
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        String token = jwtUtil.generateToken(usuario.getEmail(), usuario.getRole().name());

        return LoginResponse.builder()
                .token(token)
                .email(usuario.getEmail())
                .role(usuario.getRole().name())
                .build();
    }
}
