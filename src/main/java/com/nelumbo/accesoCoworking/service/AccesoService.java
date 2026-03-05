package com.nelumbo.accesoCoworking.service;

import com.nelumbo.accesoCoworking.dto.AccesoResponse;
import com.nelumbo.accesoCoworking.dto.IngresoRequest;
import com.nelumbo.accesoCoworking.dto.SalidaRequest;
import com.nelumbo.accesoCoworking.dto.SalidaResponse;

import java.util.List;

public interface AccesoService {
    AccesoResponse registrarIngreso(IngresoRequest request, String emailOperador);
    SalidaResponse registrarSalida(SalidaRequest request, String emailOperador);
    List<AccesoResponse> personasEnSede(String emailOperador);
    List<AccesoResponse> historial(String emailOperador, String rol);
}
