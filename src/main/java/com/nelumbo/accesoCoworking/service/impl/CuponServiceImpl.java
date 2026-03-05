package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.dto.CuponResponse;
import com.nelumbo.accesoCoworking.entity.Cupon;
import com.nelumbo.accesoCoworking.entity.Sede;
import com.nelumbo.accesoCoworking.enums.CouponStatus;
import com.nelumbo.accesoCoworking.exception.BadRequestException;
import com.nelumbo.accesoCoworking.exception.ResourceNotFoundException;
import com.nelumbo.accesoCoworking.repository.CuponRepository;
import com.nelumbo.accesoCoworking.service.CuponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CuponServiceImpl implements CuponService {

    private final CuponRepository cuponRepository;

    @Override
    public CuponResponse generarCupon(String documentoPersona, Sede sede) {
        Cupon cupon = Cupon.builder()
                .documentoPersona(documentoPersona)
                .sede(sede)
                .fechaGeneracion(LocalDateTime.now())
                .fechaVencimiento(LocalDate.now().plusDays(10))
                .estado(CouponStatus.ACTIVO)
                .build();
        return mapToResponse(cuponRepository.save(cupon));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean tieneCupon(String documentoPersona, Long sedeId) {
        return cuponRepository.existsByDocumentoPersonaAndSedeId(documentoPersona, sedeId);
    }

    @Override
    public CuponResponse usarCupon(Long cuponId) {
        Cupon cupon = cuponRepository.findById(cuponId)
                .orElseThrow(() -> new ResourceNotFoundException("Cupón no encontrado con id: " + cuponId));

        if (cupon.getEstado() != CouponStatus.ACTIVO) {
            throw new BadRequestException("El cupón no está activo. Estado actual: " + cupon.getEstado());
        }
        if (cupon.getFechaVencimiento().isBefore(LocalDate.now())) {
            cupon.setEstado(CouponStatus.EXPIRADO);
            cuponRepository.save(cupon);
            throw new BadRequestException("El cupón ha expirado");
        }

        cupon.setEstado(CouponStatus.UTILIZADO);
        cupon.setFechaUso(LocalDateTime.now());
        return mapToResponse(cuponRepository.save(cupon));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuponResponse> obtenerCuponesPorPersona(String documentoPersona) {
        return cuponRepository.findByDocumentoPersona(documentoPersona).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public void expirarCupones() {
        List<Cupon> vencidos = cuponRepository.findByEstadoAndFechaVencimientoBefore(
                CouponStatus.ACTIVO, LocalDate.now());
        vencidos.forEach(c -> c.setEstado(CouponStatus.EXPIRADO));
        cuponRepository.saveAll(vencidos);
    }

    private CuponResponse mapToResponse(Cupon c) {
        return CuponResponse.builder()
                .id(c.getId())
                .documentoPersona(c.getDocumentoPersona())
                .sedeId(c.getSede().getId())
                .sedeNombre(c.getSede().getNombre())
                .fechaGeneracion(c.getFechaGeneracion())
                .fechaVencimiento(c.getFechaVencimiento())
                .estado(c.getEstado().name())
                .fechaUso(c.getFechaUso())
                .build();
    }
}
