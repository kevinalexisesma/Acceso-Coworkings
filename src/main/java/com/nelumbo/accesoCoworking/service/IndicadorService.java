package com.nelumbo.accesoCoworking.service;

import com.nelumbo.accesoCoworking.dto.*;

import java.util.List;

public interface IndicadorService {
    List<PersonaIngresoDto> top10PersonasGlobal();
    List<PersonaIngresoDto> top10PersonasBySede(Long sedeId);
    List<AccesoResponse> primerIngreso();
    IngresosEconomicosDto ingresosEconomicos(String emailOperador, String periodo);
    List<OperadorActividadDto> top3OperadoresSemana();
    List<SedeFacturacionDto> top3SedesFacturacion();
}
