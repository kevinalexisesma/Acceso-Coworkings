package com.nelumbo.accesoCoworking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalidaResponse {
    private Long id;
    private String documentoPersona;
    private String nombrePersona;
    private LocalDateTime fechaIngreso;
    private LocalDateTime fechaSalida;
    private Double tiempoHoras;
    private BigDecimal valorPagar;
    private String estado;
}
