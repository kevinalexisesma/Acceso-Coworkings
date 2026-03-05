package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.dto.CreateOperadorRequest;
import com.nelumbo.accesoCoworking.dto.UsuarioResponse;
import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.enums.Role;
import com.nelumbo.accesoCoworking.exception.BadRequestException;
import com.nelumbo.accesoCoworking.repository.UsuarioRepository;
import com.nelumbo.accesoCoworking.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UsuarioResponse crearOperador(CreateOperadorRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("El email ya está registrado: " + request.getEmail());
        }

        Usuario usuario = Usuario.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .nombre(request.getNombre())
                .role(Role.OPERADOR)
                .activo(true)
                .build();

        return mapToResponse(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarOperadores() {
        return usuarioRepository.findByRole(Role.OPERADOR).stream()
                .map(this::mapToResponse)
                .toList();
    }

    private UsuarioResponse mapToResponse(Usuario u) {
        return UsuarioResponse.builder()
                .id(u.getId())
                .email(u.getEmail())
                .nombre(u.getNombre())
                .role(u.getRole().name())
                .build();
    }
}
