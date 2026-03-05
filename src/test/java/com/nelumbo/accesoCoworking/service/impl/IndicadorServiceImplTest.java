package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.dto.*;
import com.nelumbo.accesoCoworking.entity.OperadorSede;
import com.nelumbo.accesoCoworking.entity.RegistroAcceso;
import com.nelumbo.accesoCoworking.entity.Sede;
import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.enums.AccessStatus;
import com.nelumbo.accesoCoworking.enums.Role;
import com.nelumbo.accesoCoworking.exception.ResourceNotFoundException;
import com.nelumbo.accesoCoworking.repository.OperadorSedeRepository;
import com.nelumbo.accesoCoworking.repository.RegistroAccesoRepository;
import com.nelumbo.accesoCoworking.repository.UsuarioRepository;
import com.nelumbo.accesoCoworking.service.AccesoMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IndicadorServiceImplTest {

    @Mock
    private RegistroAccesoRepository registroAccesoRepository;
    @Mock
    private OperadorSedeRepository operadorSedeRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private AccesoMapper accesoMapper;

    @InjectMocks
    private IndicadorServiceImpl indicadorService;

    @Test
    void top10PersonasGlobal_retornaListaDeDtos() {
        Object[] fila1 = { "DOC1", "Persona 1", 5L };
        Object[] fila2 = { "DOC2", "Persona 2", 3L };
        when(registroAccesoRepository.findTopPersonasGlobal(any(Pageable.class)))
                .thenReturn(List.of(fila1, fila2));

        List<PersonaIngresoDto> result = indicadorService.top10PersonasGlobal();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getDocumentoPersona()).isEqualTo("DOC1");
        assertThat(result.get(0).getTotalIngresos()).isEqualTo(5L);
        assertThat(result.get(1).getNombrePersona()).isEqualTo("Persona 2");
    }

    @Test
    void top10PersonasGlobal_sinDatos_retornaListaVacia() {
        when(registroAccesoRepository.findTopPersonasGlobal(any())).thenReturn(List.of());

        assertThat(indicadorService.top10PersonasGlobal()).isEmpty();
    }

    @Test
    void top10PersonasBySede_retornaListaFiltradaPorSede() {
        Object[] fila = { "DOC1", "Juan", 10L };
        when(registroAccesoRepository.findTopPersonasBySede(eq(1L), any(Pageable.class)))
                .thenReturn(List.<Object[]>of(fila));

        List<PersonaIngresoDto> result = indicadorService.top10PersonasBySede(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDocumentoPersona()).isEqualTo("DOC1");
        assertThat(result.get(0).getTotalIngresos()).isEqualTo(10L);
    }

    @Test
    void primerIngreso_retornaPersonasConPrimerIngresHoy() {
        Sede sede = Sede.builder().id(1L).nombre("S").build();
        Usuario op = Usuario.builder().id(1L).nombre("Op").build();
        RegistroAcceso r = RegistroAcceso.builder()
                .id(1L).documentoPersona("DOC1").nombrePersona("Juan")
                .emailPersona("j@m.com").sede(sede).operadorIngreso(op)
                .fechaIngreso(LocalDateTime.now()).estado(AccessStatus.ACTIVO).build();
        AccesoResponse ar = AccesoResponse.builder().id(1L).build();

        when(registroAccesoRepository.findPrimerIngreso(any(LocalDateTime.class))).thenReturn(List.of(r));
        when(accesoMapper.toResponse(r)).thenReturn(ar);

        List<AccesoResponse> result = indicadorService.primerIngreso();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);
    }

    @Test
    void ingresosEconomicos_periodoHoy_retornaTotalFacturado() {
        Usuario operador = Usuario.builder().id(1L).email("op@mail.com").role(Role.OPERADOR).build();
        Sede sede = Sede.builder().id(1L).nombre("S").build();
        OperadorSede os = OperadorSede.builder().usuario(operador).sede(sede).build();

        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(operadorSedeRepository.findByUsuarioId(1L)).thenReturn(List.of(os));
        when(registroAccesoRepository.sumValorPagarBySedeAndPeriodo(
                eq(1L), any(), any(), eq(AccessStatus.FINALIZADO)))
                .thenReturn(new BigDecimal("150.00"));

        IngresosEconomicosDto result = indicadorService.ingresosEconomicos("op@mail.com", "hoy");

        assertThat(result.getPeriodo()).isEqualTo("hoy");
        assertThat(result.getTotalFacturado()).isEqualTo(new BigDecimal("150.00"));
    }

    @Test
    void ingresosEconomicos_periodoSemana_calculaRangoCorrecto() {
        Usuario operador = Usuario.builder().id(1L).email("op@mail.com").role(Role.OPERADOR).build();
        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(operadorSedeRepository.findByUsuarioId(1L)).thenReturn(List.of());

        IngresosEconomicosDto result = indicadorService.ingresosEconomicos("op@mail.com", "semana");

        assertThat(result.getPeriodo()).isEqualTo("semana");
        assertThat(result.getTotalFacturado()).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void ingresosEconomicos_periodoMes_calculaRangoCorrecto() {
        Usuario operador = Usuario.builder().id(1L).email("op@mail.com").role(Role.OPERADOR).build();
        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(operadorSedeRepository.findByUsuarioId(1L)).thenReturn(List.of());

        IngresosEconomicosDto result = indicadorService.ingresosEconomicos("op@mail.com", "mes");

        assertThat(result.getPeriodo()).isEqualTo("mes");
    }

    @Test
    void ingresosEconomicos_periodoAnio_calculaRangoCorrecto() {
        Usuario operador = Usuario.builder().id(1L).email("op@mail.com").role(Role.OPERADOR).build();
        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(operadorSedeRepository.findByUsuarioId(1L)).thenReturn(List.of());

        IngresosEconomicosDto result = indicadorService.ingresosEconomicos("op@mail.com", "anio");

        assertThat(result.getPeriodo()).isEqualTo("anio");
    }

    @Test
    void ingresosEconomicos_periodoDesconocido_usaHoyPorDefecto() {
        Usuario operador = Usuario.builder().id(1L).email("op@mail.com").role(Role.OPERADOR).build();
        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(operadorSedeRepository.findByUsuarioId(1L)).thenReturn(List.of());

        IngresosEconomicosDto result = indicadorService.ingresosEconomicos("op@mail.com", "invalido");

        assertThat(result.getPeriodo()).isEqualTo("invalido");
    }

    @Test
    void ingresosEconomicos_operadorConVariasSedes_sumaTotal() {
        Usuario operador = Usuario.builder().id(1L).email("op@mail.com").role(Role.OPERADOR).build();
        Sede s1 = Sede.builder().id(1L).nombre("S1").build();
        Sede s2 = Sede.builder().id(2L).nombre("S2").build();
        OperadorSede os1 = OperadorSede.builder().usuario(operador).sede(s1).build();
        OperadorSede os2 = OperadorSede.builder().usuario(operador).sede(s2).build();

        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(operadorSedeRepository.findByUsuarioId(1L)).thenReturn(List.of(os1, os2));
        when(registroAccesoRepository.sumValorPagarBySedeAndPeriodo(eq(1L), any(), any(), any()))
                .thenReturn(new BigDecimal("100.00"));
        when(registroAccesoRepository.sumValorPagarBySedeAndPeriodo(eq(2L), any(), any(), any()))
                .thenReturn(new BigDecimal("200.00"));

        IngresosEconomicosDto result = indicadorService.ingresosEconomicos("op@mail.com", "hoy");

        assertThat(result.getTotalFacturado()).isEqualTo(new BigDecimal("300.00"));
    }

    @Test
    void ingresosEconomicos_sedeRetornaNull_trataComoZero() {
        Usuario operador = Usuario.builder().id(1L).email("op@mail.com").role(Role.OPERADOR).build();
        Sede sede = Sede.builder().id(1L).nombre("S").build();
        OperadorSede os = OperadorSede.builder().usuario(operador).sede(sede).build();

        when(usuarioRepository.findByEmail("op@mail.com")).thenReturn(Optional.of(operador));
        when(operadorSedeRepository.findByUsuarioId(1L)).thenReturn(List.of(os));
        when(registroAccesoRepository.sumValorPagarBySedeAndPeriodo(eq(1L), any(), any(), any()))
                .thenReturn(null);

        IngresosEconomicosDto result = indicadorService.ingresosEconomicos("op@mail.com", "hoy");

        assertThat(result.getTotalFacturado()).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void ingresosEconomicos_operadorNoEncontrado_lanzaResourceNotFoundException() {
        when(usuarioRepository.findByEmail("noexiste@mail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> indicadorService.ingresosEconomicos("noexiste@mail.com", "hoy"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void top3OperadoresSemana_retornaTop3() {
        Object[] fila1 = { 1L, "Op1", 20L };
        Object[] fila2 = { 2L, "Op2", 15L };
        Object[] fila3 = { 3L, "Op3", 10L };
        when(registroAccesoRepository.findTopOperadoresByWeek(any(), any(), any()))
                .thenReturn(List.of(fila1, fila2, fila3));

        List<OperadorActividadDto> result = indicadorService.top3OperadoresSemana();

        assertThat(result).hasSize(3);
        assertThat(result.get(0).getOperadorId()).isEqualTo(1L);
        assertThat(result.get(0).getOperadorNombre()).isEqualTo("Op1");
        assertThat(result.get(0).getTotalRegistros()).isEqualTo(20L);
    }

    @Test
    void top3SedesFacturacion_retornaTop3() {
        Object[] fila1 = { 1L, "Sede A", new BigDecimal("500.00") };
        Object[] fila2 = { 2L, "Sede B", new BigDecimal("300.00") };
        when(registroAccesoRepository.findTopSedesByFacturacion(any(), any(), any(), any()))
                .thenReturn(List.of(fila1, fila2));

        List<SedeFacturacionDto> result = indicadorService.top3SedesFacturacion();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getSedeId()).isEqualTo(1L);
        assertThat(result.get(0).getSedeNombre()).isEqualTo("Sede A");
        assertThat(result.get(0).getTotalFacturado()).isEqualTo(new BigDecimal("500.00"));
    }
}
