package com.nelumbo.accesoCoworking.controller;

import com.nelumbo.accesoCoworking.config.SecurityConfig;
import com.nelumbo.accesoCoworking.dto.CuponResponse;
import com.nelumbo.accesoCoworking.exception.BadRequestException;
import com.nelumbo.accesoCoworking.exception.ResourceNotFoundException;
import com.nelumbo.accesoCoworking.security.AuthEntryPoint;
import com.nelumbo.accesoCoworking.security.CustomUserDetailsService;
import com.nelumbo.accesoCoworking.security.JwtAuthenticationFilter;
import com.nelumbo.accesoCoworking.security.JwtUtil;
import com.nelumbo.accesoCoworking.service.CuponService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CuponController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, AuthEntryPoint.class})
class CuponControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private CuponService cuponService;
    @MockitoBean private JwtUtil jwtUtil;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;

    private CuponResponse buildCuponResponse(Long id, String estado) {
        return CuponResponse.builder()
                .id(id).documentoPersona("DOC123").sedeId(1L).sedeNombre("Sede A")
                .fechaGeneracion(LocalDateTime.now()).fechaVencimiento(LocalDate.now().plusDays(10))
                .estado(estado).build();
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void usarCupon_exitoso_retorna200() throws Exception {
        CuponResponse response = buildCuponResponse(1L, "UTILIZADO");
        when(cuponService.usarCupon(1L)).thenReturn(response);

        mockMvc.perform(post("/api/cupones/1/usar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("UTILIZADO"))
                .andExpect(jsonPath("$.sedeNombre").value("Sede A"))
                .andExpect(jsonPath("$.documentoPersona").value("DOC123"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void usarCupon_noEncontrado_retorna404() throws Exception {
        when(cuponService.usarCupon(99L)).thenThrow(new ResourceNotFoundException("Cupón no encontrado"));

        mockMvc.perform(post("/api/cupones/99/usar"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void usarCupon_yaUtilizado_retorna400() throws Exception {
        when(cuponService.usarCupon(1L)).thenThrow(new BadRequestException("El cupón no está activo"));

        mockMvc.perform(post("/api/cupones/1/usar"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void usarCupon_expirado_retorna400() throws Exception {
        when(cuponService.usarCupon(1L)).thenThrow(new BadRequestException("El cupón ha expirado"));

        mockMvc.perform(post("/api/cupones/1/usar"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void usarCupon_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(post("/api/cupones/1/usar"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void usarCupon_conRolAdmin_retorna403() throws Exception {
        mockMvc.perform(post("/api/cupones/1/usar"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void cuponesPorPersona_retorna200ConLista() throws Exception {
        List<CuponResponse> cupones = List.of(
                buildCuponResponse(1L, "ACTIVO"),
                buildCuponResponse(2L, "UTILIZADO")
        );
        when(cuponService.obtenerCuponesPorPersona("DOC123")).thenReturn(cupones);

        mockMvc.perform(get("/api/cupones/persona/DOC123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].estado").value("ACTIVO"))
                .andExpect(jsonPath("$[1].estado").value("UTILIZADO"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cuponesPorPersona_conRolAdmin_retorna200() throws Exception {
        when(cuponService.obtenerCuponesPorPersona("DOC123")).thenReturn(List.of());

        mockMvc.perform(get("/api/cupones/persona/DOC123"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void cuponesPorPersona_listaVacia_retorna200() throws Exception {
        when(cuponService.obtenerCuponesPorPersona("DOC999")).thenReturn(List.of());

        mockMvc.perform(get("/api/cupones/persona/DOC999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void cuponesPorPersona_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/api/cupones/persona/DOC123"))
                .andExpect(status().isUnauthorized());
    }
}
