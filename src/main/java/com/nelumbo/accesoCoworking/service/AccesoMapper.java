package com.nelumbo.accesoCoworking.service;

import com.nelumbo.accesoCoworking.dto.AccesoResponse;
import com.nelumbo.accesoCoworking.entity.RegistroAcceso;
import org.springframework.stereotype.Component;

@Component
public class AccesoMapper {

    public AccesoResponse toResponse(RegistroAcceso r) {
        return AccesoResponse.builder()
                .id(r.getId())
                .documentoPersona(r.getDocumentoPersona())
                .nombrePersona(r.getNombrePersona())
                .emailPersona(r.getEmailPersona())
                .sedeId(r.getSede().getId())
                .sedeNombre(r.getSede().getNombre())
                .operadorIngresoNombre(r.getOperadorIngreso().getNombre())
                .fechaIngreso(r.getFechaIngreso())
                .estado(r.getEstado().name())
                .build();
    }
}
