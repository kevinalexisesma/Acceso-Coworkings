package com.nelumbo.accesoCoworking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccesoResponse {
    private Long id;
    private String documentoPersona;
    private String nombrePersona;
    private String emailPersona;
    private Long sedeId;
    private String sedeNombre;
    private String operadorIngresoNombre;
    private LocalDateTime fechaIngreso;
    private String estado;
}
