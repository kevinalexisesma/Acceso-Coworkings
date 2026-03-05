package com.nelumbo.accesoCoworking.service;

import com.nelumbo.accesoCoworking.dto.AccesoResponse;
import com.nelumbo.accesoCoworking.entity.RegistroAcceso;
import com.nelumbo.accesoCoworking.entity.Sede;
import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.enums.AccessStatus;
import com.nelumbo.accesoCoworking.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class AccesoMapperTest {

    private AccesoMapper accesoMapper;

    @BeforeEach
    void setUp() {
        accesoMapper = new AccesoMapper();
    }

    @Test
    void toResponse_mapaTodosLosCamposCorrectamente() {
        Sede sede = Sede.builder().id(1L).nombre("Sede Central").direccion("Calle 1")
                .capacidadMaxima(50).costoPorHora(new BigDecimal("10.00")).activa(true).build();

        Usuario operador = Usuario.builder().id(2L).email("op@mail.com").nombre("Operador Test")
                .password("encoded").role(Role.OPERADOR).activo(true).build();

        LocalDateTime fechaIngreso = LocalDateTime.of(2026, 1, 15, 9, 0);

        RegistroAcceso registro = RegistroAcceso.builder()
                .id(100L)
                .documentoPersona("DOC123")
                .nombrePersona("Juan Perez")
                .emailPersona("juan@mail.com")
                .sede(sede)
                .operadorIngreso(operador)
                .fechaIngreso(fechaIngreso)
                .estado(AccessStatus.ACTIVO)
                .build();

        AccesoResponse response = accesoMapper.toResponse(registro);

        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getDocumentoPersona()).isEqualTo("DOC123");
        assertThat(response.getNombrePersona()).isEqualTo("Juan Perez");
        assertThat(response.getEmailPersona()).isEqualTo("juan@mail.com");
        assertThat(response.getSedeId()).isEqualTo(1L);
        assertThat(response.getSedeNombre()).isEqualTo("Sede Central");
        assertThat(response.getOperadorIngresoNombre()).isEqualTo("Operador Test");
        assertThat(response.getFechaIngreso()).isEqualTo(fechaIngreso);
        assertThat(response.getEstado()).isEqualTo("ACTIVO");
    }

    @Test
    void toResponse_estadoFinalizado_mapaCorrecto() {
        Sede sede = Sede.builder().id(2L).nombre("Sede Norte").build();
        Usuario operador = Usuario.builder().id(3L).nombre("Op Norte").build();
        RegistroAcceso registro = RegistroAcceso.builder()
                .id(200L).documentoPersona("DOC999").nombrePersona("Maria")
                .emailPersona("maria@mail.com").sede(sede).operadorIngreso(operador)
                .fechaIngreso(LocalDateTime.now()).estado(AccessStatus.FINALIZADO).build();

        AccesoResponse response = accesoMapper.toResponse(registro);

        assertThat(response.getEstado()).isEqualTo("FINALIZADO");
        assertThat(response.getSedeNombre()).isEqualTo("Sede Norte");
        assertThat(response.getOperadorIngresoNombre()).isEqualTo("Op Norte");
    }
}
