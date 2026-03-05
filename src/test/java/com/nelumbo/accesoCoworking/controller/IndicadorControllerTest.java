package com.nelumbo.accesoCoworking.controller;

import com.nelumbo.accesoCoworking.config.SecurityConfig;
import com.nelumbo.accesoCoworking.dto.*;
import com.nelumbo.accesoCoworking.security.AuthEntryPoint;
import com.nelumbo.accesoCoworking.security.CustomUserDetailsService;
import com.nelumbo.accesoCoworking.security.JwtAuthenticationFilter;
import com.nelumbo.accesoCoworking.security.JwtUtil;
import com.nelumbo.accesoCoworking.service.IndicadorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IndicadorController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, AuthEntryPoint.class})
class IndicadorControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private IndicadorService indicadorService;
    @MockitoBean private JwtUtil jwtUtil;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void top10PersonasGlobal_retorna200ConLista() throws Exception {
        List<PersonaIngresoDto> personas = List.of(
                PersonaIngresoDto.builder().documentoPersona("DOC1").nombrePersona("Juan").totalIngresos(10L).build(),
                PersonaIngresoDto.builder().documentoPersona("DOC2").nombrePersona("Ana").totalIngresos(8L).build()
        );
        when(indicadorService.top10PersonasGlobal()).thenReturn(personas);

        mockMvc.perform(get("/api/indicadores/top-personas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].documentoPersona").value("DOC1"))
                .andExpect(jsonPath("$[0].totalIngresos").value(10));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void top10PersonasGlobal_conRolOperador_retorna200() throws Exception {
        when(indicadorService.top10PersonasGlobal()).thenReturn(List.of());

        mockMvc.perform(get("/api/indicadores/top-personas"))
                .andExpect(status().isOk());
    }

    @Test
    void top10PersonasGlobal_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/api/indicadores/top-personas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void top10PersonasBySede_retorna200() throws Exception {
        List<PersonaIngresoDto> personas = List.of(
                PersonaIngresoDto.builder().documentoPersona("DOC1").nombrePersona("Juan").totalIngresos(5L).build()
        );
        when(indicadorService.top10PersonasBySede(1L)).thenReturn(personas);

        mockMvc.perform(get("/api/indicadores/top-personas-sede/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombrePersona").value("Juan"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void primerIngreso_retorna200() throws Exception {
        AccesoResponse ar = AccesoResponse.builder()
                .id(1L).documentoPersona("DOC1").nombrePersona("Juan")
                .emailPersona("j@m.com").sedeId(1L).sedeNombre("Sede A")
                .operadorIngresoNombre("Op").fechaIngreso(LocalDateTime.now())
                .estado("ACTIVO").build();
        when(indicadorService.primerIngreso()).thenReturn(List.of(ar));

        mockMvc.perform(get("/api/indicadores/primer-ingreso"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].documentoPersona").value("DOC1"));
    }

    @Test
    @WithMockUser(username = "op@mail.com", roles = "OPERADOR")
    void ingresosEconomicos_conPeriodoHoy_retorna200() throws Exception {
        IngresosEconomicosDto dto = IngresosEconomicosDto.builder()
                .periodo("hoy").totalFacturado(new BigDecimal("150.00")).build();
        when(indicadorService.ingresosEconomicos(anyString(), anyString())).thenReturn(dto);

        mockMvc.perform(get("/api/indicadores/ingresos-economicos")
                        .param("periodo", "hoy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodo").value("hoy"))
                .andExpect(jsonPath("$.totalFacturado").value(150.00));
    }

    @Test
    @WithMockUser(username = "op@mail.com", roles = "OPERADOR")
    void ingresosEconomicos_sinParametro_usaHoyPorDefecto_retorna200() throws Exception {
        IngresosEconomicosDto dto = IngresosEconomicosDto.builder()
                .periodo("hoy").totalFacturado(BigDecimal.ZERO).build();
        when(indicadorService.ingresosEconomicos(anyString(), anyString())).thenReturn(dto);

        mockMvc.perform(get("/api/indicadores/ingresos-economicos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void ingresosEconomicos_conRolAdmin_retorna403() throws Exception {
        mockMvc.perform(get("/api/indicadores/ingresos-economicos"))
                .andExpect(status().isForbidden());
    }

    @Test
    void ingresosEconomicos_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/api/indicadores/ingresos-economicos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void top3OperadoresSemana_retorna200() throws Exception {
        List<OperadorActividadDto> operadores = List.of(
                OperadorActividadDto.builder().operadorId(1L).operadorNombre("Op1").totalRegistros(20L).build(),
                OperadorActividadDto.builder().operadorId(2L).operadorNombre("Op2").totalRegistros(15L).build()
        );
        when(indicadorService.top3OperadoresSemana()).thenReturn(operadores);

        mockMvc.perform(get("/api/indicadores/top-operadores-semana"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].operadorNombre").value("Op1"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void top3OperadoresSemana_conRolOperador_retorna403() throws Exception {
        mockMvc.perform(get("/api/indicadores/top-operadores-semana"))
                .andExpect(status().isForbidden());
    }

    @Test
    void top3OperadoresSemana_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/api/indicadores/top-operadores-semana"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void top3SedesFacturacion_retorna200() throws Exception {
        List<SedeFacturacionDto> sedes = List.of(
                SedeFacturacionDto.builder().sedeId(1L).sedeNombre("Sede A").totalFacturado(new BigDecimal("500.00")).build()
        );
        when(indicadorService.top3SedesFacturacion()).thenReturn(sedes);

        mockMvc.perform(get("/api/indicadores/top-sedes-facturacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sedeNombre").value("Sede A"))
                .andExpect(jsonPath("$[0].totalFacturado").value(500.00));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void top3SedesFacturacion_conRolOperador_retorna403() throws Exception {
        mockMvc.perform(get("/api/indicadores/top-sedes-facturacion"))
                .andExpect(status().isForbidden());
    }

    @Test
    void top3SedesFacturacion_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/api/indicadores/top-sedes-facturacion"))
                .andExpect(status().isUnauthorized());
    }
}
