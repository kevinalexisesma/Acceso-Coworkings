package com.nelumbo.accesoCoworking.controller;

import com.nelumbo.accesoCoworking.dto.CuponResponse;
import com.nelumbo.accesoCoworking.service.CuponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cupones")
@RequiredArgsConstructor
@Tag(name = "Cupones")
@SecurityRequirement(name = "Bearer Authentication")
public class CuponController {

    private final CuponService cuponService;

    @PostMapping("/{id}/usar")
    @PreAuthorize("hasRole('OPERADOR')")
    @Operation(summary = "Marcar cupón como usado (OPERADOR)")
    public ResponseEntity<CuponResponse> usarCupon(@PathVariable Long id) {
        return ResponseEntity.ok(cuponService.usarCupon(id));
    }

    @GetMapping("/persona/{documento}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @Operation(summary = "Consultar cupones de una persona (ADMIN/OPERADOR)")
    public ResponseEntity<List<CuponResponse>> cuponesPorPersona(@PathVariable String documento) {
        return ResponseEntity.ok(cuponService.obtenerCuponesPorPersona(documento));
    }
}
