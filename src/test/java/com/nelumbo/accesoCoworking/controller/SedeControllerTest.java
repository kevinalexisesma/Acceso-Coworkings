package com.nelumbo.accesoCoworking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nelumbo.accesoCoworking.config.SecurityConfig;
import com.nelumbo.accesoCoworking.dto.AsociarOperadorSedeRequest;
import com.nelumbo.accesoCoworking.dto.SedeRequest;
import com.nelumbo.accesoCoworking.dto.SedeResponse;
import com.nelumbo.accesoCoworking.exception.BadRequestException;
import com.nelumbo.accesoCoworking.exception.ResourceNotFoundException;
import com.nelumbo.accesoCoworking.security.AuthEntryPoint;
import com.nelumbo.accesoCoworking.security.CustomUserDetailsService;
import com.nelumbo.accesoCoworking.security.JwtAuthenticationFilter;
import com.nelumbo.accesoCoworking.security.JwtUtil;
import com.nelumbo.accesoCoworking.service.SedeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SedeController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, AuthEntryPoint.class})
class SedeControllerTest {

    @Autowired private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean private SedeService sedeService;
    @MockitoBean private JwtUtil jwtUtil;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;

    private SedeRequest buildSedeRequest() {
        return new SedeRequest("Sede A", "Calle 1", 50, new BigDecimal("10.00"));
    }

    private SedeResponse buildSedeResponse(Long id) {
        return SedeResponse.builder()
                .id(id).nombre("Sede A").direccion("Calle 1")
                .capacidadMaxima(50).costoPorHora(new BigDecimal("10.00"))
                .activa(true).ocupacionActual(0L).build();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void crearSede_datosValidos_retorna201() throws Exception {
        when(sedeService.crearSede(any())).thenReturn(buildSedeResponse(1L));

        mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildSedeRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Sede A"))
                .andExpect(jsonPath("$.activa").value(true));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void crearSede_conRolOperador_retorna403() throws Exception {
        mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildSedeRequest())))
                .andExpect(status().isForbidden());
    }

    @Test
    void crearSede_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildSedeRequest())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void crearSede_nombreVacio_retorna400() throws Exception {
        SedeRequest request = new SedeRequest("", "Calle 1", 50, new BigDecimal("10.00"));

        mockMvc.perform(post("/api/sedes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void listarSedes_retorna200ConLista() throws Exception {
        when(sedeService.listarSedes()).thenReturn(List.of(buildSedeResponse(1L), buildSedeResponse(2L)));

        mockMvc.perform(get("/api/sedes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerSede_encontrada_retorna200() throws Exception {
        when(sedeService.obtenerSede(1L)).thenReturn(buildSedeResponse(1L));

        mockMvc.perform(get("/api/sedes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ocupacionActual").value(0));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerSede_noEncontrada_retorna404() throws Exception {
        when(sedeService.obtenerSede(99L)).thenThrow(new ResourceNotFoundException("Sede no encontrada"));

        mockMvc.perform(get("/api/sedes/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void obtenerSede_conRolOperador_retorna200() throws Exception {
        when(sedeService.obtenerSede(1L)).thenReturn(buildSedeResponse(1L));

        mockMvc.perform(get("/api/sedes/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void actualizarSede_datosValidos_retorna200() throws Exception {
        when(sedeService.actualizarSede(eq(1L), any())).thenReturn(buildSedeResponse(1L));

        mockMvc.perform(put("/api/sedes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildSedeRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Sede A"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void actualizarSede_noEncontrada_retorna404() throws Exception {
        when(sedeService.actualizarSede(eq(99L), any()))
                .thenThrow(new ResourceNotFoundException("Sede no encontrada"));

        mockMvc.perform(put("/api/sedes/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildSedeRequest())))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void eliminarSede_retorna204() throws Exception {
        doNothing().when(sedeService).eliminarSede(1L);

        mockMvc.perform(delete("/api/sedes/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void eliminarSede_noEncontrada_retorna404() throws Exception {
        doThrow(new ResourceNotFoundException("Sede no encontrada")).when(sedeService).eliminarSede(99L);

        mockMvc.perform(delete("/api/sedes/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void asignarOperador_retorna200ConMensaje() throws Exception {
        AsociarOperadorSedeRequest request = new AsociarOperadorSedeRequest(1L, 2L);
        doNothing().when(sedeService).asociarOperador(any());

        mockMvc.perform(post("/api/sedes/asignar-operador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Operador asignado a la sede exitosamente"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void asignarOperador_error_retorna400() throws Exception {
        AsociarOperadorSedeRequest request = new AsociarOperadorSedeRequest(1L, 2L);
        doThrow(new BadRequestException("El operador ya está asignado")).when(sedeService).asociarOperador(any());

        mockMvc.perform(post("/api/sedes/asignar-operador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listarSedes_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/api/sedes"))
                .andExpect(status().isUnauthorized());
    }
}
