package com.nelumbo.accesoCoworking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SedeResponse {
    private Long id;
    private String nombre;
    private String direccion;
    private Integer capacidadMaxima;
    private BigDecimal costoPorHora;
    private Boolean activa;
    private long ocupacionActual;
}
