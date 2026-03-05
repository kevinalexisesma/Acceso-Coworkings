package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.dto.AccesoResponse;
import com.nelumbo.accesoCoworking.dto.IngresoRequest;
import com.nelumbo.accesoCoworking.dto.SalidaRequest;
import com.nelumbo.accesoCoworking.dto.SalidaResponse;
import com.nelumbo.accesoCoworking.entity.OperadorSede;
import com.nelumbo.accesoCoworking.entity.RegistroAcceso;
import com.nelumbo.accesoCoworking.entity.Sede;
import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.enums.AccessStatus;
import com.nelumbo.accesoCoworking.enums.Role;
import com.nelumbo.accesoCoworking.exception.*;
import com.nelumbo.accesoCoworking.repository.OperadorSedeRepository;
import com.nelumbo.accesoCoworking.repository.RegistroAccesoRepository;
import com.nelumbo.accesoCoworking.repository.SedeRepository;
import com.nelumbo.accesoCoworking.repository.UsuarioRepository;
import com.nelumbo.accesoCoworking.service.AccesoMapper;
import com.nelumbo.accesoCoworking.service.CuponService;
import com.nelumbo.accesoCoworking.service.NotificacionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccesoServiceImplTest {

    @Mock
    private RegistroAccesoRepository registroAccesoRepository;
    @Mock
    private SedeRepository sedeRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private OperadorSedeRepository operadorSedeRepository;
    @Mock
    private CuponService cuponService;
    @Mock
    private NotificacionService notificacionService;
    @Mock
    private AccesoMapper accesoMapper;

    @InjectMocks
    private AccesoServiceImpl accesoService;

    private Usuario buildOperador(Long id) {
        return Usuario.builder().id(id).email("op@mail.com").nombre("Operador").role(Role.OPERADOR).build();
    }

    private Sede buildSede(Long id) {
        return Sede.builder()
                .id(id).nombre("Sede A").direccion("Calle 1")
                .capacidadMaxima(10).costoPorHora(new BigDecimal("5.00")).activa(true)
                .build();
    }

    private IngresoRequest buildIngresoRequest() {
        return new IngresoRequest("DOC123", "Juan Perez", "juan@mail.com", 1L);
    }

    // ========================= registrarIngreso =========================

    @Test
    void registrarIngreso_exitoso_retornaAccesoResponse() {
        IngresoRequest request = buildIngresoRequest();
        Usuario operador = buildOperador(1L);
        Sede sede = buildSede(1L);
        RegistroAcceso registroGuardado = RegistroAcceso.builder()
                .id(100L).documentoPersona("DOC123").nombrePersona("Juan Perez")
                .emailPersona("juan@mail.com").sede(sede).operadorIngreso(operador)
                .fechaIngreso(LocalDateTime.now()).estado(AccessStatus.ACTIVO)
                .build();
        AccesoResponse expected = AccesoResponse.builder().id(100L).documentoPersona("DOC123").build();

        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(sedeRepository.findById(1L)).thenReturn(Optional.of(sede));
        when(operadorSedeRepository.existsByUsuarioIdAndSedeId(1L, 1L)).thenReturn(true);
        when(registroAccesoRepository.findByDocumentoPersonaAndEstado("DOC123", AccessStatus.ACTIVO))
                .thenReturn(Optional.empty());
        when(registroAccesoRepository.countBySedeIdAndEstado(1L, AccessStatus.ACTIVO)).thenReturn(0L);
        when(registroAccesoRepository.save(any())).thenReturn(registroGuardado);
        when(accesoMapper.toResponse(registroGuardado)).thenReturn(expected);

        AccesoResponse result = accesoService.registrarIngreso(request, "op@mail.com");

        assertThat(result.getId()).isEqualTo(100L);
        verify(registroAccesoRepository).save(any(RegistroAcceso.class));
    }

    @Test
    void registrarIngreso_operadorNoEncontrado_lanzaResourceNotFoundException() {
        when(usuarioRepository.findByEmail("noexiste@mail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accesoService.registrarIngreso(buildIngresoRequest(), "noexiste@mail.com"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Operador");
    }

    @Test
    void registrarIngreso_sedeNoEncontrada_lanzaResourceNotFoundException() {
        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(buildOperador(1L)));
        when(sedeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accesoService.registrarIngreso(buildIngresoRequest(), "op@mail.com"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Sede");
    }

    @Test
    void registrarIngreso_operadorNoAsignado_lanzaUnauthorizedException() {
        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(buildOperador(1L)));
        when(sedeRepository.findById(1L)).thenReturn(Optional.of(buildSede(1L)));
        when(operadorSedeRepository.existsByUsuarioIdAndSedeId(1L, 1L)).thenReturn(false);

        assertThatThrownBy(() -> accesoService.registrarIngreso(buildIngresoRequest(), "op@mail.com"))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("asignación");
    }

    @Test
    void registrarIngreso_documentoConIngresoActivo_lanzaIngresoActivoException() {
        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(buildOperador(1L)));
        when(sedeRepository.findById(1L)).thenReturn(Optional.of(buildSede(1L)));
        when(operadorSedeRepository.existsByUsuarioIdAndSedeId(1L, 1L)).thenReturn(true);
        when(registroAccesoRepository.findByDocumentoPersonaAndEstado("DOC123", AccessStatus.ACTIVO))
                .thenReturn(Optional.of(new RegistroAcceso()));

        assertThatThrownBy(() -> accesoService.registrarIngreso(buildIngresoRequest(), "op@mail.com"))
                .isInstanceOf(IngresoActivoException.class)
                .hasMessageContaining("DOC123");
    }

    @Test
    void registrarIngreso_capacidadExcedida_lanzaCapacidadExcedidaException() {
        Sede sede = buildSede(1L);
        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(buildOperador(1L)));
        when(sedeRepository.findById(1L)).thenReturn(Optional.of(sede));
        when(operadorSedeRepository.existsByUsuarioIdAndSedeId(1L, 1L)).thenReturn(true);
        when(registroAccesoRepository.findByDocumentoPersonaAndEstado("DOC123", AccessStatus.ACTIVO))
                .thenReturn(Optional.empty());
        when(registroAccesoRepository.countBySedeIdAndEstado(1L, AccessStatus.ACTIVO))
                .thenReturn(10L); // igual a capacidad máxima (10)

        assertThatThrownBy(() -> accesoService.registrarIngreso(buildIngresoRequest(), "op@mail.com"))
                .isInstanceOf(CapacidadExcedidaException.class)
                .hasMessageContaining("Sede A");
    }

    // ========================= registrarSalida =========================

    @Test
    void registrarSalida_exitoso_sinGenerarCupon() {
        SalidaRequest request = new SalidaRequest("DOC123", 1L);
        Usuario operador = buildOperador(1L);
        Sede sede = buildSede(1L);
        RegistroAcceso registro = RegistroAcceso.builder()
                .id(100L).documentoPersona("DOC123").nombrePersona("Juan")
                .emailPersona("juan@mail.com").sede(sede).operadorIngreso(operador)
                .fechaIngreso(LocalDateTime.now().minusHours(2)).estado(AccessStatus.ACTIVO)
                .build();

        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(registroAccesoRepository.findByDocumentoPersonaAndSedeIdAndEstado("DOC123", 1L, AccessStatus.ACTIVO))
                .thenReturn(Optional.of(registro));
        when(registroAccesoRepository.save(any())).thenReturn(registro);
        when(registroAccesoRepository.sumHorasByDocumentoAndSede("DOC123", 1L, AccessStatus.FINALIZADO))
                .thenReturn(5.0);

        SalidaResponse response = accesoService.registrarSalida(request, "op@mail.com");

        assertThat(registro.getEstado()).isEqualTo(AccessStatus.FINALIZADO);
        assertThat(registro.getFechaSalida()).isNotNull();
        verify(cuponService, never()).generarCupon(any(), any());
        verify(notificacionService, never()).enviarNotificacion(any(), any(), any(), any());
    }

    @Test
    void registrarSalida_exitoso_acumula20horas_generaCuponYNotificacion() {
        SalidaRequest request = new SalidaRequest("DOC123", 1L);
        Usuario operador = buildOperador(1L);
        Sede sede = buildSede(1L);
        RegistroAcceso registro = RegistroAcceso.builder()
                .id(100L).documentoPersona("DOC123").nombrePersona("Juan")
                .emailPersona("juan@mail.com").sede(sede).operadorIngreso(operador)
                .fechaIngreso(LocalDateTime.now().minusHours(3)).estado(AccessStatus.ACTIVO)
                .build();

        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(registroAccesoRepository.findByDocumentoPersonaAndSedeIdAndEstado("DOC123", 1L, AccessStatus.ACTIVO))
                .thenReturn(Optional.of(registro));
        when(registroAccesoRepository.save(any())).thenReturn(registro);
        when(registroAccesoRepository.sumHorasByDocumentoAndSede("DOC123", 1L, AccessStatus.FINALIZADO))
                .thenReturn(21.0); // > 20 horas
        when(cuponService.tieneCupon("DOC123", 1L)).thenReturn(false);

        accesoService.registrarSalida(request, "op@mail.com");

        verify(cuponService).generarCupon("DOC123", sede);
        verify(notificacionService).enviarNotificacion(eq("juan@mail.com"), eq("DOC123"), any(), eq("Sede A"));
    }

    @Test
    void registrarSalida_mas20horas_peroYaTieneCupon_noGeneraCupon() {
        SalidaRequest request = new SalidaRequest("DOC123", 1L);
        Usuario operador = buildOperador(1L);
        Sede sede = buildSede(1L);
        RegistroAcceso registro = RegistroAcceso.builder()
                .documentoPersona("DOC123").emailPersona("juan@mail.com").sede(sede)
                .operadorIngreso(operador).fechaIngreso(LocalDateTime.now().minusHours(1))
                .estado(AccessStatus.ACTIVO).build();

        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(registroAccesoRepository.findByDocumentoPersonaAndSedeIdAndEstado("DOC123", 1L, AccessStatus.ACTIVO))
                .thenReturn(Optional.of(registro));
        when(registroAccesoRepository.save(any())).thenReturn(registro);
        when(registroAccesoRepository.sumHorasByDocumentoAndSede("DOC123", 1L, AccessStatus.FINALIZADO))
                .thenReturn(25.0);
        when(cuponService.tieneCupon("DOC123", 1L)).thenReturn(true);

        accesoService.registrarSalida(request, "op@mail.com");

        verify(cuponService, never()).generarCupon(any(), any());
    }

    @Test
    void registrarSalida_sinIngresoActivo_lanzaSinIngresoActivoException() {
        SalidaRequest request = new SalidaRequest("DOC123", 1L);
        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(buildOperador(1L)));
        when(registroAccesoRepository.findByDocumentoPersonaAndSedeIdAndEstado("DOC123", 1L, AccessStatus.ACTIVO))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> accesoService.registrarSalida(request, "op@mail.com"))
                .isInstanceOf(SinIngresoActivoException.class)
                .hasMessageContaining("DOC123");
    }

    @Test
    void registrarSalida_operadorNoEncontrado_lanzaResourceNotFoundException() {
        SalidaRequest request = new SalidaRequest("DOC123", 1L);
        when(usuarioRepository.findByEmail("noexiste@mail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accesoService.registrarSalida(request, "noexiste@mail.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ========================= personasEnSede =========================

    @Test
    void personasEnSede_retornaPersonasActivas() {
        Usuario operador = buildOperador(1L);
        Sede sede = buildSede(1L);
        OperadorSede os = OperadorSede.builder().usuario(operador).sede(sede).build();
        RegistroAcceso registro = RegistroAcceso.builder()
                .id(1L).documentoPersona("DOC123").sede(sede).operadorIngreso(operador)
                .estado(AccessStatus.ACTIVO).fechaIngreso(LocalDateTime.now())
                .nombrePersona("Juan").emailPersona("juan@mail.com").build();
        AccesoResponse expected = AccesoResponse.builder().id(1L).build();

        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(operadorSedeRepository.findByUsuarioId(1L)).thenReturn(List.of(os));
        when(registroAccesoRepository.findBySedeIdAndEstado(1L, AccessStatus.ACTIVO))
                .thenReturn(List.of(registro));
        when(accesoMapper.toResponse(registro)).thenReturn(expected);

        List<AccesoResponse> result = accesoService.personasEnSede("op@mail.com");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);
    }

    @Test
    void personasEnSede_operadorNoEncontrado_lanzaResourceNotFoundException() {
        when(usuarioRepository.findByEmail("noexiste@mail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accesoService.personasEnSede("noexiste@mail.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ========================= historial =========================

    @Test
    void historial_esAdmin_retornaTodosLosRegistros() {
        RegistroAcceso r1 = RegistroAcceso.builder().id(1L).build();
        RegistroAcceso r2 = RegistroAcceso.builder().id(2L).build();
        AccesoResponse ar1 = AccesoResponse.builder().id(1L).build();
        AccesoResponse ar2 = AccesoResponse.builder().id(2L).build();

        when(registroAccesoRepository.findAll()).thenReturn(List.of(r1, r2));
        when(accesoMapper.toResponse(r1)).thenReturn(ar1);
        when(accesoMapper.toResponse(r2)).thenReturn(ar2);

        List<AccesoResponse> result = accesoService.historial("admin@mail.com", "ROLE_ADMIN");

        assertThat(result).hasSize(2);
        verify(usuarioRepository, never()).findByEmail(any());
    }

    @Test
    void historial_esOperador_retornaRegistrosDeSusSedes() {
        Usuario operador = buildOperador(1L);
        Sede sede = buildSede(1L);
        OperadorSede os = OperadorSede.builder().usuario(operador).sede(sede).build();
        RegistroAcceso r = RegistroAcceso.builder().id(10L).build();
        AccesoResponse ar = AccesoResponse.builder().id(10L).build();

        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(operadorSedeRepository.findByUsuarioId(1L)).thenReturn(List.of(os));
        when(registroAccesoRepository.findBySedeId(1L)).thenReturn(List.of(r));
        when(accesoMapper.toResponse(r)).thenReturn(ar);

        List<AccesoResponse> result = accesoService.historial("op@mail.com", "ROLE_OPERADOR");

        assertThat(result).hasSize(1);
        verify(registroAccesoRepository, never()).findAll();
    }

    @Test
    void historial_operadorNoEncontrado_lanzaResourceNotFoundException() {
        when(usuarioRepository.findByEmail("noexiste@mail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accesoService.historial("noexiste@mail.com", "ROLE_OPERADOR"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
