package com.nelumbo.accesoCoworking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalidaRequest {

    @NotBlank(message = "El documento de la persona es obligatorio")
    private String documentoPersona;

    @NotNull(message = "El ID de sede es obligatorio")
    private Long sedeId;
}
