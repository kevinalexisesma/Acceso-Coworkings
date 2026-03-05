package com.nelumbo.accesoCoworking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuponResponse {
    private Long id;
    private String documentoPersona;
    private Long sedeId;
    private String sedeNombre;
    private LocalDateTime fechaGeneracion;
    private LocalDate fechaVencimiento;
    private String estado;
    private LocalDateTime fechaUso;
}
