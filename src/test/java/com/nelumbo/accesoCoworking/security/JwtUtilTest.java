package com.nelumbo.accesoCoworking.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String SECRET = "test-secret-key-for-unit-tests-must-be-at-least-32-chars-long";
    private static final long EXPIRATION = 3600000L;

    @BeforeEach
    void setUp() throws Exception {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expiration", EXPIRATION);
        // Invocar @PostConstruct manualmente
        Method init = JwtUtil.class.getDeclaredMethod("init");
        init.setAccessible(true);
        init.invoke(jwtUtil);
    }

    @Test
    void generateToken_retornaTokenNoNulo() {
        String token = jwtUtil.generateToken("user@mail.com", "ADMIN");
        assertThat(token).isNotNull().isNotBlank();
    }

    @Test
    void validateToken_tokenValido_retornaTrue() {
        String token = jwtUtil.generateToken("user@mail.com", "OPERADOR");
        assertThat(jwtUtil.validateToken(token)).isTrue();
    }

    @Test
    void validateToken_tokenInvalido_retornaFalse() {
        assertThat(jwtUtil.validateToken("token.invalido.aqui")).isFalse();
    }

    @Test
    void validateToken_tokenVacio_retornaFalse() {
        assertThat(jwtUtil.validateToken("")).isFalse();
    }

    @Test
    void validateToken_tokenMalformado_retornaFalse() {
        assertThat(jwtUtil.validateToken("Bearer eyJhbGc.WRONG")).isFalse();
    }

    @Test
    void getEmailFromToken_retornaEmailCorrecto() {
        String token = jwtUtil.generateToken("admin@mail.com", "ADMIN");
        assertThat(jwtUtil.getEmailFromToken(token)).isEqualTo("admin@mail.com");
    }

    @Test
    void getRoleFromToken_retornaRolCorrecto() {
        String token = jwtUtil.generateToken("op@mail.com", "OPERADOR");
        assertThat(jwtUtil.getRoleFromToken(token)).isEqualTo("OPERADOR");
    }

    @Test
    void generateToken_diferentesUsuarios_generaTokensDiferentes() {
        String token1 = jwtUtil.generateToken("user1@mail.com", "ADMIN");
        String token2 = jwtUtil.generateToken("user2@mail.com", "OPERADOR");
        assertThat(token1).isNotEqualTo(token2);
    }

    @Test
    void getEmailFromToken_conRolAdmin_retornaEmailCorrecto() {
        String token = jwtUtil.generateToken("admin@company.com", "ADMIN");
        assertThat(jwtUtil.getEmailFromToken(token)).isEqualTo("admin@company.com");
        assertThat(jwtUtil.getRoleFromToken(token)).isEqualTo("ADMIN");
    }
}
