package com.nelumbo.accesoCoworking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperadorActividadDto {
    private Long operadorId;
    private String operadorNombre;
    private Long totalRegistros;
}
