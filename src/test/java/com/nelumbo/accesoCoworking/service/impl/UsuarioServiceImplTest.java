package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.dto.CreateOperadorRequest;
import com.nelumbo.accesoCoworking.dto.UsuarioResponse;
import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.enums.Role;
import com.nelumbo.accesoCoworking.exception.BadRequestException;
import com.nelumbo.accesoCoworking.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @Test
    void crearOperador_emailNuevo_retornaUsuarioResponse() {
        CreateOperadorRequest request = new CreateOperadorRequest("nuevo@mail.com", "pass123", "Nuevo Operador");
        Usuario saved = Usuario.builder()
                .id(1L)
                .email("nuevo@mail.com")
                .nombre("Nuevo Operador")
                .role(Role.OPERADOR)
                .activo(true)
                .build();

        when(usuarioRepository.existsByEmail("nuevo@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("pass123")).thenReturn("encodedPass");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(saved);

        UsuarioResponse response = usuarioService.crearOperador(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("nuevo@mail.com");
        assertThat(response.getNombre()).isEqualTo("Nuevo Operador");
        assertThat(response.getRole()).isEqualTo("OPERADOR");
    }

    @Test
    void crearOperador_emailExistente_lanzaBadRequestException() {
        CreateOperadorRequest request = new CreateOperadorRequest("existe@mail.com", "pass", "Nombre");
        when(usuarioRepository.existsByEmail("existe@mail.com")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.crearOperador(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("existe@mail.com");

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void crearOperador_guardaConPasswordEncriptado() {
        CreateOperadorRequest request = new CreateOperadorRequest("op@mail.com", "rawpass", "Op");
        when(usuarioRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("rawpass")).thenReturn("hashed");
        Usuario saved = Usuario.builder().id(2L).email("op@mail.com").nombre("Op").role(Role.OPERADOR).build();
        when(usuarioRepository.save(any())).thenReturn(saved);

        usuarioService.crearOperador(request);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("hashed");
        assertThat(captor.getValue().getRole()).isEqualTo(Role.OPERADOR);
        assertThat(captor.getValue().getActivo()).isTrue();
    }

    @Test
    void listarOperadores_retornaListaDeOperadores() {
        Usuario u1 = Usuario.builder().id(1L).email("op1@m.com").nombre("Op1").role(Role.OPERADOR).build();
        Usuario u2 = Usuario.builder().id(2L).email("op2@m.com").nombre("Op2").role(Role.OPERADOR).build();
        when(usuarioRepository.findByRole(Role.OPERADOR)).thenReturn(List.of(u1, u2));

        List<UsuarioResponse> result = usuarioService.listarOperadores();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getEmail()).isEqualTo("op1@m.com");
        assertThat(result.get(1).getEmail()).isEqualTo("op2@m.com");
    }

    @Test
    void listarOperadores_sinOperadores_retornaListaVacia() {
        when(usuarioRepository.findByRole(Role.OPERADOR)).thenReturn(List.of());

        List<UsuarioResponse> result = usuarioService.listarOperadores();

        assertThat(result).isEmpty();
    }
}
