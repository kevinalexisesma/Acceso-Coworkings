package com.nelumbo.accesoCoworking.service;

import com.nelumbo.accesoCoworking.dto.CuponResponse;
import com.nelumbo.accesoCoworking.entity.Sede;

import java.util.List;

public interface CuponService {
    CuponResponse generarCupon(String documentoPersona, Sede sede);
    boolean tieneCupon(String documentoPersona, Long sedeId);
    CuponResponse usarCupon(Long cuponId);
    List<CuponResponse> obtenerCuponesPorPersona(String documentoPersona);
    void expirarCupones();
}
