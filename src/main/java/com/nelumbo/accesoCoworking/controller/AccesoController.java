package com.nelumbo.accesoCoworking.controller;

import com.nelumbo.accesoCoworking.dto.AccesoResponse;
import com.nelumbo.accesoCoworking.dto.IngresoRequest;
import com.nelumbo.accesoCoworking.dto.SalidaRequest;
import com.nelumbo.accesoCoworking.dto.SalidaResponse;
import com.nelumbo.accesoCoworking.service.AccesoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accesos")
@RequiredArgsConstructor
@Tag(name = "Accesos")
@SecurityRequirement(name = "Bearer Authentication")
public class AccesoController {

    private final AccesoService accesoService;

    @PostMapping("/ingreso")
    @PreAuthorize("hasRole('OPERADOR')")
    @Operation(summary = "Registrar ingreso de persona (OPERADOR)")
    public ResponseEntity<AccesoResponse> registrarIngreso(@RequestBody @Valid IngresoRequest request,
                                                            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accesoService.registrarIngreso(request, userDetails.getUsername()));
    }

    @PostMapping("/salida")
    @PreAuthorize("hasRole('OPERADOR')")
    @Operation(summary = "Registrar salida de persona (OPERADOR)")
    public ResponseEntity<SalidaResponse> registrarSalida(@RequestBody @Valid SalidaRequest request,
                                                           @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(accesoService.registrarSalida(request, userDetails.getUsername()));
    }

    @GetMapping("/personas-en-sede")
    @PreAuthorize("hasRole('OPERADOR')")
    @Operation(summary = "Personas actualmente en las sedes del operador (OPERADOR)")
    public ResponseEntity<List<AccesoResponse>> personasEnSede(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(accesoService.personasEnSede(userDetails.getUsername()));
    }

    @GetMapping("/historial")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @Operation(summary = "Historial de accesos (ADMIN: global, OPERADOR: su sede)")
    public ResponseEntity<List<AccesoResponse>> historial(@AuthenticationPrincipal UserDetails userDetails) {
        String rol = userDetails.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(accesoService.historial(userDetails.getUsername(), rol));
    }
}
