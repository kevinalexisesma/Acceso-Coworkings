package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.dto.CuponResponse;
import com.nelumbo.accesoCoworking.entity.Cupon;
import com.nelumbo.accesoCoworking.entity.Sede;
import com.nelumbo.accesoCoworking.enums.CouponStatus;
import com.nelumbo.accesoCoworking.exception.BadRequestException;
import com.nelumbo.accesoCoworking.exception.ResourceNotFoundException;
import com.nelumbo.accesoCoworking.repository.CuponRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CuponServiceImplTest {

    @Mock
    private CuponRepository cuponRepository;

    @InjectMocks
    private CuponServiceImpl cuponService;

    private Sede buildSede() {
        return Sede.builder().id(1L).nombre("Sede Test").direccion("Calle 1")
                .capacidadMaxima(50).costoPorHora(new BigDecimal("10.00")).activa(true).build();
    }

    private Cupon buildCupon(CouponStatus status, LocalDate vencimiento) {
        return Cupon.builder()
                .id(1L).documentoPersona("DOC123").sede(buildSede())
                .fechaGeneracion(LocalDateTime.now())
                .fechaVencimiento(vencimiento)
                .estado(status)
                .build();
    }

    @Test
    void generarCupon_guardaCuponConEstadoActivo() {
        Sede sede = buildSede();
        Cupon guardado = buildCupon(CouponStatus.ACTIVO, LocalDate.now().plusDays(10));
        when(cuponRepository.save(any(Cupon.class))).thenReturn(guardado);

        CuponResponse response = cuponService.generarCupon("DOC123", sede);

        assertThat(response.getDocumentoPersona()).isEqualTo("DOC123");
        assertThat(response.getEstado()).isEqualTo("ACTIVO");
        assertThat(response.getSedeId()).isEqualTo(1L);

        ArgumentCaptor<Cupon> captor = ArgumentCaptor.forClass(Cupon.class);
        verify(cuponRepository).save(captor.capture());
        assertThat(captor.getValue().getEstado()).isEqualTo(CouponStatus.ACTIVO);
        assertThat(captor.getValue().getFechaVencimiento()).isEqualTo(LocalDate.now().plusDays(10));
    }

    @Test
    void tieneCupon_existeCupon_retornaTrue() {
        when(cuponRepository.existsByDocumentoPersonaAndSedeId("DOC123", 1L)).thenReturn(true);

        assertThat(cuponService.tieneCupon("DOC123", 1L)).isTrue();
    }

    @Test
    void tieneCupon_noExisteCupon_retornaFalse() {
        when(cuponRepository.existsByDocumentoPersonaAndSedeId("DOC123", 1L)).thenReturn(false);

        assertThat(cuponService.tieneCupon("DOC123", 1L)).isFalse();
    }

    @Test
    void usarCupon_exitoso_cambiaEstadoAUtilizado() {
        Cupon cupon = buildCupon(CouponStatus.ACTIVO, LocalDate.now().plusDays(5));
        when(cuponRepository.findById(1L)).thenReturn(Optional.of(cupon));
        when(cuponRepository.save(any())).thenReturn(cupon);

        CuponResponse response = cuponService.usarCupon(1L);

        assertThat(cupon.getEstado()).isEqualTo(CouponStatus.UTILIZADO);
        assertThat(cupon.getFechaUso()).isNotNull();
        assertThat(response.getEstado()).isEqualTo("UTILIZADO");
    }

    @Test
    void usarCupon_noEncontrado_lanzaResourceNotFoundException() {
        when(cuponRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cuponService.usarCupon(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void usarCupon_noActivo_estadoUtilizado_lanzaBadRequestException() {
        Cupon cupon = buildCupon(CouponStatus.UTILIZADO, LocalDate.now().plusDays(5));
        when(cuponRepository.findById(1L)).thenReturn(Optional.of(cupon));

        assertThatThrownBy(() -> cuponService.usarCupon(1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("UTILIZADO");
    }

    @Test
    void usarCupon_noActivo_estadoExpirado_lanzaBadRequestException() {
        Cupon cupon = buildCupon(CouponStatus.EXPIRADO, LocalDate.now().plusDays(5));
        when(cuponRepository.findById(1L)).thenReturn(Optional.of(cupon));

        assertThatThrownBy(() -> cuponService.usarCupon(1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("EXPIRADO");
    }

    @Test
    void usarCupon_vencido_setaEstadoExpiradoYLanzaException() {
        Cupon cupon = buildCupon(CouponStatus.ACTIVO, LocalDate.now().minusDays(1));
        when(cuponRepository.findById(1L)).thenReturn(Optional.of(cupon));
        when(cuponRepository.save(any())).thenReturn(cupon);

        assertThatThrownBy(() -> cuponService.usarCupon(1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("expirado");

        assertThat(cupon.getEstado()).isEqualTo(CouponStatus.EXPIRADO);
        verify(cuponRepository).save(cupon);
    }

    @Test
    void obtenerCuponesPorPersona_retornaListaDeCupones() {
        Cupon c1 = buildCupon(CouponStatus.ACTIVO, LocalDate.now().plusDays(5));
        Cupon c2 = buildCupon(CouponStatus.UTILIZADO, LocalDate.now().plusDays(1));
        c2.setId(2L);
        when(cuponRepository.findByDocumentoPersona("DOC123")).thenReturn(List.of(c1, c2));

        List<CuponResponse> result = cuponService.obtenerCuponesPorPersona("DOC123");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getEstado()).isEqualTo("ACTIVO");
        assertThat(result.get(1).getEstado()).isEqualTo("UTILIZADO");
    }

    @Test
    void obtenerCuponesPorPersona_sinCupones_retornaListaVacia() {
        when(cuponRepository.findByDocumentoPersona("DOC999")).thenReturn(List.of());

        List<CuponResponse> result = cuponService.obtenerCuponesPorPersona("DOC999");

        assertThat(result).isEmpty();
    }

    @Test
    void expirarCupones_actualizaCuponesVencidos() {
        Cupon c1 = buildCupon(CouponStatus.ACTIVO, LocalDate.now().minusDays(2));
        Cupon c2 = buildCupon(CouponStatus.ACTIVO, LocalDate.now().minusDays(1));
        c2.setId(2L);
        when(cuponRepository.findByEstadoAndFechaVencimientoBefore(eq(CouponStatus.ACTIVO), any()))
                .thenReturn(List.of(c1, c2));

        cuponService.expirarCupones();

        assertThat(c1.getEstado()).isEqualTo(CouponStatus.EXPIRADO);
        assertThat(c2.getEstado()).isEqualTo(CouponStatus.EXPIRADO);
        verify(cuponRepository).saveAll(List.of(c1, c2));
    }

    @Test
    void expirarCupones_sinCuponesVencidos_noHaceNada() {
        when(cuponRepository.findByEstadoAndFechaVencimientoBefore(any(), any()))
                .thenReturn(List.of());

        cuponService.expirarCupones();

        verify(cuponRepository).saveAll(List.of());
    }
}
