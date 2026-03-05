package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.dto.LoginRequest;
import com.nelumbo.accesoCoworking.dto.LoginResponse;
import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.enums.Role;
import com.nelumbo.accesoCoworking.repository.UsuarioRepository;
import com.nelumbo.accesoCoworking.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void login_credencialesValidas_retornaLoginResponse() {
        LoginRequest request = new LoginRequest("admin@mail.com", "admin");
        Usuario usuario = Usuario.builder()
                .id(1L)
                .email("admin@mail.com")
                .password("encodedPassword")
                .nombre("Admin")
                .role(Role.ADMIN)
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);
        when(usuarioRepository.findByEmail("admin@mail.com")).thenReturn(Optional.of(usuario));
        when(jwtUtil.generateToken("admin@mail.com", "ADMIN")).thenReturn("jwt-token");

        LoginResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getEmail()).isEqualTo("admin@mail.com");
        assertThat(response.getRole()).isEqualTo("ADMIN");
        verify(authenticationManager).authenticate(any());
        verify(jwtUtil).generateToken("admin@mail.com", "ADMIN");
    }

    @Test
    void login_credencialesInvalidas_lanzaBadCredentialsException() {
        LoginRequest request = new LoginRequest("admin@mail.com", "wrong");
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
        verify(usuarioRepository, never()).findByEmail(any());
    }

    @Test
    void login_usuarioNoEncontradoDespuesDeAutenticar_lanzaUsernameNotFoundException() {
        LoginRequest request = new LoginRequest("ghost@mail.com", "pass");
        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(usuarioRepository.findByEmail("ghost@mail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("Usuario no encontrado");
    }

    @Test
    void login_operadorRole_retornaRolCorrecto() {
        LoginRequest request = new LoginRequest("op@mail.com", "pass");
        Usuario operador = Usuario.builder()
                .email("op@mail.com")
                .password("enc")
                .nombre("Operador")
                .role(Role.OPERADOR)
                .build();

        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(jwtUtil.generateToken("op@mail.com", "OPERADOR")).thenReturn("op-token");

        LoginResponse response = authService.login(request);

        assertThat(response.getRole()).isEqualTo("OPERADOR");
        assertThat(response.getToken()).isEqualTo("op-token");
    }
}
