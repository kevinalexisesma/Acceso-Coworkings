package com.nelumbo.accesoCoworking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nelumbo.accesoCoworking.config.SecurityConfig;
import com.nelumbo.accesoCoworking.dto.CreateOperadorRequest;
import com.nelumbo.accesoCoworking.dto.UsuarioResponse;
import com.nelumbo.accesoCoworking.exception.BadRequestException;
import com.nelumbo.accesoCoworking.security.AuthEntryPoint;
import com.nelumbo.accesoCoworking.security.CustomUserDetailsService;
import com.nelumbo.accesoCoworking.security.JwtAuthenticationFilter;
import com.nelumbo.accesoCoworking.security.JwtUtil;
import com.nelumbo.accesoCoworking.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, AuthEntryPoint.class})
class UsuarioControllerTest {

    @Autowired private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean private UsuarioService usuarioService;
    @MockitoBean private JwtUtil jwtUtil;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void crearOperador_conDatosValidos_retorna201() throws Exception {
        CreateOperadorRequest request = new CreateOperadorRequest("nuevo@mail.com", "pass123", "Nuevo Op");
        UsuarioResponse response = UsuarioResponse.builder()
                .id(1L).email("nuevo@mail.com").nombre("Nuevo Op").role("OPERADOR").build();

        when(usuarioService.crearOperador(any())).thenReturn(response);

        mockMvc.perform(post("/api/usuarios/operador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("nuevo@mail.com"))
                .andExpect(jsonPath("$.role").value("OPERADOR"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void crearOperador_emailDuplicado_retorna400() throws Exception {
        CreateOperadorRequest request = new CreateOperadorRequest("existe@mail.com", "pass", "Op");
        when(usuarioService.crearOperador(any())).thenThrow(new BadRequestException("El email ya está registrado"));

        mockMvc.perform(post("/api/usuarios/operador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void crearOperador_emailInvalido_retorna400() throws Exception {
        CreateOperadorRequest request = new CreateOperadorRequest("no-es-email", "pass", "Op");

        mockMvc.perform(post("/api/usuarios/operador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crearOperador_sinAutenticacion_retorna401() throws Exception {
        CreateOperadorRequest request = new CreateOperadorRequest("nuevo@mail.com", "pass", "Op");

        mockMvc.perform(post("/api/usuarios/operador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    void crearOperador_conRolOperador_retorna403() throws Exception {
        CreateOperadorRequest request = new CreateOperadorRequest("nuevo@mail.com", "pass", "Op");

        mockMvc.perform(post("/api/usuarios/operador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void listarOperadores_retorna200ConLista() throws Exception {
        List<UsuarioResponse> operadores = List.of(
                UsuarioResponse.builder().id(1L).email("op1@mail.com").nombre("Op1").role("OPERADOR").build(),
                UsuarioResponse.builder().id(2L).email("op2@mail.com").nombre("Op2").role("OPERADOR").build()
        );
        when(usuarioService.listarOperadores()).thenReturn(operadores);

        mockMvc.perform(get("/api/usuarios/operadores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").value("op1@mail.com"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void listarOperadores_listaVacia_retorna200() throws Exception {
        when(usuarioService.listarOperadores()).thenReturn(List.of());

        mockMvc.perform(get("/api/usuarios/operadores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void listarOperadores_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/api/usuarios/operadores"))
                .andExpect(status().isUnauthorized());
    }
}
