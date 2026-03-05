package com.nelumbo.accesoCoworking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nelumbo.accesoCoworking.config.SecurityConfig;
import com.nelumbo.accesoCoworking.dto.LoginRequest;
import com.nelumbo.accesoCoworking.dto.LoginResponse;
import com.nelumbo.accesoCoworking.security.AuthEntryPoint;
import com.nelumbo.accesoCoworking.security.CustomUserDetailsService;
import com.nelumbo.accesoCoworking.security.JwtAuthenticationFilter;
import com.nelumbo.accesoCoworking.security.JwtUtil;
import com.nelumbo.accesoCoworking.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, AuthEntryPoint.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void login_credencialesValidas_retorna200ConToken() throws Exception {
        LoginRequest request = new LoginRequest("admin@mail.com", "admin");
        LoginResponse response = LoginResponse.builder()
                .token("jwt-token-123")
                .email("admin@mail.com")
                .role("ADMIN")
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-123"))
                .andExpect(jsonPath("$.email").value("admin@mail.com"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void login_emailInvalido_retorna400() throws Exception {
        LoginRequest request = new LoginRequest("no-es-email", "password");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_camposVacios_retorna400() throws Exception {
        LoginRequest request = new LoginRequest("", "");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_credencialesInvalidas_retorna401() throws Exception {
        LoginRequest request = new LoginRequest("admin@mail.com", "wrongpassword");
        when(authService.login(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_passwordVacio_retorna400() throws Exception {
        LoginRequest request = new LoginRequest("admin@mail.com", "");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
