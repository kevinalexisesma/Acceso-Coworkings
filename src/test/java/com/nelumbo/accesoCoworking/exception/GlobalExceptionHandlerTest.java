package com.nelumbo.accesoCoworking.exception;

import com.nelumbo.accesoCoworking.dto.ApiErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleBadRequest_retorna400() {
        BadRequestException ex = new BadRequestException("Dato inválido");
        ResponseEntity<ApiErrorResponse> response = handler.handleBadRequest(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(400);
        assertThat(response.getBody().getMessage()).isEqualTo("Dato inválido");
        assertThat(response.getBody().getTimestamp()).isNotNull();
    }

    @Test
    void handleNotFound_retorna404() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Recurso no encontrado");
        ResponseEntity<ApiErrorResponse> response = handler.handleNotFound(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().getStatus()).isEqualTo(404);
        assertThat(response.getBody().getMessage()).isEqualTo("Recurso no encontrado");
    }

    @Test
    void handleCapacidad_retorna400() {
        CapacidadExcedidaException ex = new CapacidadExcedidaException("Capacidad excedida");
        ResponseEntity<ApiErrorResponse> response = handler.handleCapacidad(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("Capacidad excedida");
    }

    @Test
    void handleIngresoActivo_retorna400() {
        IngresoActivoException ex = new IngresoActivoException("Ya tiene ingreso activo");
        ResponseEntity<ApiErrorResponse> response = handler.handleIngresoActivo(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("Ya tiene ingreso activo");
    }

    @Test
    void handleSinIngreso_retorna400() {
        SinIngresoActivoException ex = new SinIngresoActivoException("Sin ingreso activo");
        ResponseEntity<ApiErrorResponse> response = handler.handleSinIngreso(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("Sin ingreso activo");
    }

    @Test
    void handleUnauthorized_retorna403() {
        UnauthorizedException ex = new UnauthorizedException("No autorizado");
        ResponseEntity<ApiErrorResponse> response = handler.handleUnauthorized(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody().getStatus()).isEqualTo(403);
        assertThat(response.getBody().getMessage()).isEqualTo("No autorizado");
    }

    @Test
    void handleAccessDenied_retorna403() {
        AccessDeniedException ex = new AccessDeniedException("Acceso denegado");
        ResponseEntity<ApiErrorResponse> response = handler.handleAccessDenied(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody().getStatus()).isEqualTo(403);
        assertThat(response.getBody().getMessage()).contains("Acceso denegado");
    }

    @Test
    void handleBadCredentials_retorna401() {
        BadCredentialsException ex = new BadCredentialsException("Credenciales incorrectas");
        ResponseEntity<ApiErrorResponse> response = handler.handleBadCredentials(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody().getStatus()).isEqualTo(401);
        assertThat(response.getBody().getMessage()).contains("Credenciales");
    }

    @Test
    void handleValidation_retorna400ConListaDeErrores() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("obj", "email", "no puede estar vacío");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<ApiErrorResponse> response = handler.handleValidation(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("Error de validación");
        assertThat(response.getBody().getErrors()).hasSize(1);
        assertThat(response.getBody().getErrors().get(0)).contains("email");
    }

    @Test
    void handleValidation_multiplesCamposInvalidos_listaConTodosLosErrores() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError e1 = new FieldError("obj", "email", "es obligatorio");
        FieldError e2 = new FieldError("obj", "password", "mínimo 6 caracteres");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(e1, e2));

        ResponseEntity<ApiErrorResponse> response = handler.handleValidation(ex);

        assertThat(response.getBody().getErrors()).hasSize(2);
    }

    @Test
    void handleGeneral_retorna500() {
        Exception ex = new RuntimeException("Error inesperado");
        ResponseEntity<ApiErrorResponse> response = handler.handleGeneral(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().getStatus()).isEqualTo(500);
        assertThat(response.getBody().getMessage()).isEqualTo("Error interno del servidor");
        assertThat(response.getBody().getErrors()).contains("Error inesperado");
    }
}
