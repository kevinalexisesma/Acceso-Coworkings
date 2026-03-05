package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.dto.AsociarOperadorSedeRequest;
import com.nelumbo.accesoCoworking.dto.SedeRequest;
import com.nelumbo.accesoCoworking.dto.SedeResponse;
import com.nelumbo.accesoCoworking.entity.OperadorSede;
import com.nelumbo.accesoCoworking.entity.Sede;
import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.enums.AccessStatus;
import com.nelumbo.accesoCoworking.enums.Role;
import com.nelumbo.accesoCoworking.exception.BadRequestException;
import com.nelumbo.accesoCoworking.exception.ResourceNotFoundException;
import com.nelumbo.accesoCoworking.repository.OperadorSedeRepository;
import com.nelumbo.accesoCoworking.repository.RegistroAccesoRepository;
import com.nelumbo.accesoCoworking.repository.SedeRepository;
import com.nelumbo.accesoCoworking.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SedeServiceImplTest {

    @Mock
    private SedeRepository sedeRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private OperadorSedeRepository operadorSedeRepository;
    @Mock
    private RegistroAccesoRepository registroAccesoRepository;

    @InjectMocks
    private SedeServiceImpl sedeService;

    private Sede buildSede(Long id) {
        return Sede.builder()
                .id(id)
                .nombre("Sede Test")
                .direccion("Calle 1")
                .capacidadMaxima(50)
                .costoPorHora(new BigDecimal("10.00"))
                .activa(true)
                .build();
    }

    private SedeRequest buildSedeRequest() {
        return new SedeRequest("Sede Test", "Calle 1", 50, new BigDecimal("10.00"));
    }

    @Test
    void crearSede_retornaSedeResponse() {
        Sede sede = buildSede(1L);
        when(sedeRepository.save(any(Sede.class))).thenReturn(sede);
        when(registroAccesoRepository.countBySedeIdAndEstado(1L, AccessStatus.ACTIVO)).thenReturn(0L);

        SedeResponse response = sedeService.crearSede(buildSedeRequest());

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getNombre()).isEqualTo("Sede Test");
        assertThat(response.getCapacidadMaxima()).isEqualTo(50);
        assertThat(response.getOcupacionActual()).isEqualTo(0L);
        assertThat(response.getActiva()).isTrue();
    }

    @Test
    void listarSedes_retornaTodasLasSedes() {
        Sede s1 = buildSede(1L);
        Sede s2 = buildSede(2L);
        when(sedeRepository.findAll()).thenReturn(List.of(s1, s2));
        when(registroAccesoRepository.countBySedeIdAndEstado(anyLong(), any())).thenReturn(0L);

        List<SedeResponse> result = sedeService.listarSedes();

        assertThat(result).hasSize(2);
    }

    @Test
    void obtenerSede_encontrada_retornaSedeResponse() {
        Sede sede = buildSede(1L);
        when(sedeRepository.findById(1L)).thenReturn(Optional.of(sede));
        when(registroAccesoRepository.countBySedeIdAndEstado(1L, AccessStatus.ACTIVO)).thenReturn(5L);

        SedeResponse response = sedeService.obtenerSede(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getOcupacionActual()).isEqualTo(5L);
    }

    @Test
    void obtenerSede_noEncontrada_lanzaResourceNotFoundException() {
        when(sedeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sedeService.obtenerSede(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void actualizarSede_success_actualizaCampos() {
        Sede sede = buildSede(1L);
        SedeRequest request = new SedeRequest("Nuevo Nombre", "Nueva Dir", 100, new BigDecimal("20.00"));
        when(sedeRepository.findById(1L)).thenReturn(Optional.of(sede));
        when(sedeRepository.save(any())).thenReturn(sede);
        when(registroAccesoRepository.countBySedeIdAndEstado(anyLong(), any())).thenReturn(0L);

        SedeResponse response = sedeService.actualizarSede(1L, request);

        verify(sedeRepository).save(sede);
        assertThat(sede.getNombre()).isEqualTo("Nuevo Nombre");
        assertThat(sede.getDireccion()).isEqualTo("Nueva Dir");
        assertThat(sede.getCapacidadMaxima()).isEqualTo(100);
    }

    @Test
    void actualizarSede_noEncontrada_lanzaResourceNotFoundException() {
        when(sedeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sedeService.actualizarSede(99L, buildSedeRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void eliminarSede_desactivaSede() {
        Sede sede = buildSede(1L);
        when(sedeRepository.findById(1L)).thenReturn(Optional.of(sede));

        sedeService.eliminarSede(1L);

        assertThat(sede.getActiva()).isFalse();
        verify(sedeRepository).save(sede);
    }

    @Test
    void eliminarSede_noEncontrada_lanzaResourceNotFoundException() {
        when(sedeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sedeService.eliminarSede(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void asociarOperador_success_guardaRelacion() {
        AsociarOperadorSedeRequest request = new AsociarOperadorSedeRequest(1L, 2L);
        Usuario operador = Usuario.builder().id(1L).role(Role.OPERADOR).build();
        Sede sede = buildSede(2L);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(operador));
        when(sedeRepository.findById(2L)).thenReturn(Optional.of(sede));
        when(operadorSedeRepository.existsByUsuarioIdAndSedeId(1L, 2L)).thenReturn(false);

        sedeService.asociarOperador(request);

        ArgumentCaptor<OperadorSede> captor = ArgumentCaptor.forClass(OperadorSede.class);
        verify(operadorSedeRepository).save(captor.capture());
        assertThat(captor.getValue().getUsuario()).isEqualTo(operador);
        assertThat(captor.getValue().getSede()).isEqualTo(sede);
    }

    @Test
    void asociarOperador_usuarioNoEncontrado_lanzaResourceNotFoundException() {
        AsociarOperadorSedeRequest request = new AsociarOperadorSedeRequest(99L, 2L);
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sedeService.asociarOperador(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Usuario");
    }

    @Test
    void asociarOperador_usuarioNoEsOperador_lanzaBadRequestException() {
        AsociarOperadorSedeRequest request = new AsociarOperadorSedeRequest(1L, 2L);
        Usuario admin = Usuario.builder().id(1L).role(Role.ADMIN).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> sedeService.asociarOperador(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("OPERADOR");
    }

    @Test
    void asociarOperador_sedeNoEncontrada_lanzaResourceNotFoundException() {
        AsociarOperadorSedeRequest request = new AsociarOperadorSedeRequest(1L, 99L);
        Usuario operador = Usuario.builder().id(1L).role(Role.OPERADOR).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(operador));
        when(sedeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sedeService.asociarOperador(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Sede");
    }

    @Test
    void asociarOperador_yaAsignado_lanzaBadRequestException() {
        AsociarOperadorSedeRequest request = new AsociarOperadorSedeRequest(1L, 2L);
        Usuario operador = Usuario.builder().id(1L).role(Role.OPERADOR).build();
        Sede sede = buildSede(2L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(operador));
        when(sedeRepository.findById(2L)).thenReturn(Optional.of(sede));
        when(operadorSedeRepository.existsByUsuarioIdAndSedeId(1L, 2L)).thenReturn(true);

        assertThatThrownBy(() -> sedeService.asociarOperador(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("ya está asignado");
    }
}
