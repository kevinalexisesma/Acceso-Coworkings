package com.nelumbo.accesoCoworking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nelumbo.accesoCoworking.config.SecurityConfig;
import com.nelumbo.accesoCoworking.dto.AccesoResponse;
import com.nelumbo.accesoCoworking.dto.IngresoRequest;
import com.nelumbo.accesoCoworking.dto.SalidaRequest;
import com.nelumbo.accesoCoworking.dto.SalidaResponse;
import com.nelumbo.accesoCoworking.enums.AccessStatus;
import com.nelumbo.accesoCoworking.exception.CapacidadExcedidaException;
import com.nelumbo.accesoCoworking.exception.IngresoActivoException;
import com.nelumbo.accesoCoworking.exception.SinIngresoActivoException;
import com.nelumbo.accesoCoworking.security.AuthEntryPoint;
import com.nelumbo.accesoCoworking.security.CustomUserDetailsService;
import com.nelumbo.accesoCoworking.security.JwtAuthenticationFilter;
import com.nelumbo.accesoCoworking.security.JwtUtil;
import com.nelumbo.accesoCoworking.service.AccesoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccesoController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, AuthEntryPoint.class})
class AccesoControllerTest {

    @Autowired private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean private AccesoService accesoService;
    @MockitoBean private JwtUtil jwtUtil;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;

    private AccesoResponse buildAccesoResponse() {
        return AccesoResponse.builder()
                .id(1L).documentoPersona("DOC123").nombrePersona("Juan")
                .emailPersona("juan@mail.com").sedeId(1L).sedeNombre("Sede A")
                .operadorIngresoNombre("Operador").fechaIngreso(LocalDateTime.now())
                .estado(AccessStatus.ACTIVO.name()).build();
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void registrarIngreso_exitoso_retorna201() throws Exception {
        IngresoRequest request = new IngresoRequest("DOC123", "Juan Perez", "juan@mail.com", 1L);
        when(accesoService.registrarIngreso(any(), anyString())).thenReturn(buildAccesoResponse());

        mockMvc.perform(post("/api/accesos/ingreso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.documentoPersona").value("DOC123"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void registrarIngreso_documentoVacio_retorna400() throws Exception {
        IngresoRequest request = new IngresoRequest("", "Juan", "juan@mail.com", 1L);

        mockMvc.perform(post("/api/accesos/ingreso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void registrarIngreso_emailPersonaInvalido_retorna400() throws Exception {
        IngresoRequest request = new IngresoRequest("DOC123", "Juan", "no-es-email", 1L);

        mockMvc.perform(post("/api/accesos/ingreso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void registrarIngreso_capacidadExcedida_retorna400() throws Exception {
        IngresoRequest request = new IngresoRequest("DOC123", "Juan", "juan@mail.com", 1L);
        when(accesoService.registrarIngreso(any(), anyString()))
                .thenThrow(new CapacidadExcedidaException("Capacidad máxima alcanzada"));

        mockMvc.perform(post("/api/accesos/ingreso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void registrarIngreso_ingresoActivo_retorna400() throws Exception {
        IngresoRequest request = new IngresoRequest("DOC123", "Juan", "juan@mail.com", 1L);
        when(accesoService.registrarIngreso(any(), anyString()))
                .thenThrow(new IngresoActivoException("Ya tiene ingreso activo"));

        mockMvc.perform(post("/api/accesos/ingreso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrarIngreso_sinAutenticacion_retorna401() throws Exception {
        IngresoRequest request = new IngresoRequest("DOC123", "Juan", "juan@mail.com", 1L);

        mockMvc.perform(post("/api/accesos/ingreso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void registrarIngreso_conRolAdmin_retorna403() throws Exception {
        IngresoRequest request = new IngresoRequest("DOC123", "Juan", "juan@mail.com", 1L);

        mockMvc.perform(post("/api/accesos/ingreso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void registrarSalida_exitoso_retorna200() throws Exception {
        SalidaRequest request = new SalidaRequest("DOC123", 1L);
        SalidaResponse response = SalidaResponse.builder()
                .id(1L).documentoPersona("DOC123").nombrePersona("Juan")
                .fechaIngreso(LocalDateTime.now().minusHours(2)).fechaSalida(LocalDateTime.now())
                .tiempoHoras(2.0).valorPagar(new BigDecimal("20.00")).estado("FINALIZADO").build();

        when(accesoService.registrarSalida(any(), anyString())).thenReturn(response);

        mockMvc.perform(post("/api/accesos/salida")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FINALIZADO"))
                .andExpect(jsonPath("$.valorPagar").value(20.0));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void registrarSalida_sinIngresoActivo_retorna400() throws Exception {
        SalidaRequest request = new SalidaRequest("DOC123", 1L);
        when(accesoService.registrarSalida(any(), anyString()))
                .thenThrow(new SinIngresoActivoException("Sin ingreso activo"));

        mockMvc.perform(post("/api/accesos/salida")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void personasEnSede_retorna200ConLista() throws Exception {
        when(accesoService.personasEnSede(anyString())).thenReturn(List.of(buildAccesoResponse()));

        mockMvc.perform(get("/api/accesos/personas-en-sede"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].sedeNombre").value("Sede A"));
    }

    @Test
    @WithMockUser(username = "admin@mail.com", roles = "ADMIN")
    void historial_admin_retorna200() throws Exception {
        when(accesoService.historial(anyString(), anyString()))
                .thenReturn(List.of(buildAccesoResponse(), buildAccesoResponse()));

        mockMvc.perform(get("/api/accesos/historial"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser(username = "op@mail.com", roles = "OPERADOR")
    void historial_operador_retorna200() throws Exception {
        when(accesoService.historial(anyString(), anyString()))
                .thenReturn(List.of(buildAccesoResponse()));

        mockMvc.perform(get("/api/accesos/historial"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void historial_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/api/accesos/historial"))
                .andExpect(status().isUnauthorized());
    }
}
