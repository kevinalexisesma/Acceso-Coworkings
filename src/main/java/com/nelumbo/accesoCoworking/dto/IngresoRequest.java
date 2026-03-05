package com.nelumbo.accesoCoworking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IngresoRequest {

    @NotBlank(message = "El documento de la persona es obligatorio")
    private String documentoPersona;

    @NotBlank(message = "El nombre de la persona es obligatorio")
    private String nombrePersona;

    @NotBlank(message = "El email de la persona es obligatorio")
    @Email(message = "Formato de email inválido")
    private String emailPersona;

    @NotNull(message = "El ID de sede es obligatorio")
    private Long sedeId;
}
