package com.nelumbo.accesoCoworking.security;

import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.enums.Role;
import com.nelumbo.accesoCoworking.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadUserByUsername_usuarioExistente_retornaUserDetails() {
        Usuario usuario = Usuario.builder()
                .id(1L)
                .email("admin@mail.com")
                .password("encodedPassword")
                .nombre("Admin")
                .role(Role.ADMIN)
                .activo(true)
                .build();
        when(usuarioRepository.findByEmail("admin@mail.com")).thenReturn(Optional.of(usuario));

        UserDetails userDetails = userDetailsService.loadUserByUsername("admin@mail.com");

        assertThat(userDetails.getUsername()).isEqualTo("admin@mail.com");
        assertThat(userDetails.getPassword()).isEqualTo("encodedPassword");
        assertThat(userDetails.getAuthorities()).hasSize(1);
        assertThat(userDetails.getAuthorities().iterator().next().getAuthority())
                .isEqualTo("ROLE_ADMIN");
    }

    @Test
    void loadUserByUsername_operador_retornaRolOperador() {
        Usuario operador = Usuario.builder()
                .email("op@mail.com")
                .password("encoded")
                .nombre("Operador")
                .role(Role.OPERADOR)
                .build();
        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));

        UserDetails userDetails = userDetailsService.loadUserByUsername("op@mail.com");

        assertThat(userDetails.getAuthorities().iterator().next().getAuthority())
                .isEqualTo("ROLE_OPERADOR");
    }

    @Test
    void loadUserByUsername_usuarioNoExistente_lanzaUsernameNotFoundException() {
        when(usuarioRepository.findByEmail("noexiste@mail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("noexiste@mail.com"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("noexiste@mail.com");
    }
}
