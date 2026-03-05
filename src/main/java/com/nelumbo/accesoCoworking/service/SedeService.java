package com.nelumbo.accesoCoworking.service;

import com.nelumbo.accesoCoworking.dto.AsociarOperadorSedeRequest;
import com.nelumbo.accesoCoworking.dto.SedeRequest;
import com.nelumbo.accesoCoworking.dto.SedeResponse;

import java.util.List;

public interface SedeService {
    SedeResponse crearSede(SedeRequest request);
    List<SedeResponse> listarSedes();
    SedeResponse obtenerSede(Long id);
    SedeResponse actualizarSede(Long id, SedeRequest request);
    void eliminarSede(Long id);
    void asociarOperador(AsociarOperadorSedeRequest request);
}
