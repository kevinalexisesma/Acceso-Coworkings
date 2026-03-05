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
public class IngresosEconomicosDto {
    private String periodo;
    private BigDecimal totalFacturado;
}
