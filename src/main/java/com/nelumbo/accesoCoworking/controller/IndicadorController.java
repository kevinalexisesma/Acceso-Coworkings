package com.nelumbo.accesoCoworking.controller;

import com.nelumbo.accesoCoworking.dto.*;
import com.nelumbo.accesoCoworking.service.IndicadorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/indicadores")
@RequiredArgsConstructor
@Tag(name = "Indicadores")
@SecurityRequirement(name = "Bearer Authentication")
public class IndicadorController {

    private final IndicadorService indicadorService;

    @GetMapping("/top-personas")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @Operation(summary = "Top 10 personas con más ingresos (global)")
    public ResponseEntity<List<PersonaIngresoDto>> top10PersonasGlobal() {
        return ResponseEntity.ok(indicadorService.top10PersonasGlobal());
    }

    @GetMapping("/top-personas-sede/{sedeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @Operation(summary = "Top 10 personas con más ingresos por sede")
    public ResponseEntity<List<PersonaIngresoDto>> top10PersonasBySede(@PathVariable Long sedeId) {
        return ResponseEntity.ok(indicadorService.top10PersonasBySede(sedeId));
    }

    @GetMapping("/primer-ingreso")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @Operation(summary = "Personas con primer ingreso hoy")
    public ResponseEntity<List<AccesoResponse>> primerIngreso() {
        return ResponseEntity.ok(indicadorService.primerIngreso());
    }

    @GetMapping("/ingresos-economicos")
    @PreAuthorize("hasRole('OPERADOR')")
    @Operation(summary = "Ingresos económicos del operador por período (hoy|semana|mes|anio)")
    public ResponseEntity<IngresosEconomicosDto> ingresosEconomicos(
            @RequestParam(defaultValue = "hoy") String periodo,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(indicadorService.ingresosEconomicos(userDetails.getUsername(), periodo));
    }

    @GetMapping("/top-operadores-semana")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Top 3 operadores por registros en la semana (ADMIN)")
    public ResponseEntity<List<OperadorActividadDto>> top3OperadoresSemana() {
        return ResponseEntity.ok(indicadorService.top3OperadoresSemana());
    }

    @GetMapping("/top-sedes-facturacion")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Top 3 sedes por facturación semanal (ADMIN)")
    public ResponseEntity<List<SedeFacturacionDto>> top3SedesFacturacion() {
        return ResponseEntity.ok(indicadorService.top3SedesFacturacion());
    }
}
