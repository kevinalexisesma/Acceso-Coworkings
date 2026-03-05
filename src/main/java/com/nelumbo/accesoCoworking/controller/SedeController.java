package com.nelumbo.accesoCoworking.controller;

import com.nelumbo.accesoCoworking.dto.AsociarOperadorSedeRequest;
import com.nelumbo.accesoCoworking.dto.SedeRequest;
import com.nelumbo.accesoCoworking.dto.SedeResponse;
import com.nelumbo.accesoCoworking.service.SedeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sedes")
@RequiredArgsConstructor
@Tag(name = "Sedes")
@SecurityRequirement(name = "Bearer Authentication")
public class SedeController {

    private final SedeService sedeService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear sede (ADMIN)")
    public ResponseEntity<SedeResponse> crearSede(@RequestBody @Valid SedeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sedeService.crearSede(request));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar todas las sedes (ADMIN)")
    public ResponseEntity<List<SedeResponse>> listarSedes() {
        return ResponseEntity.ok(sedeService.listarSedes());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    @Operation(summary = "Obtener sede por ID (ADMIN/OPERADOR)")
    public ResponseEntity<SedeResponse> obtenerSede(@PathVariable Long id) {
        return ResponseEntity.ok(sedeService.obtenerSede(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar sede (ADMIN)")
    public ResponseEntity<SedeResponse> actualizarSede(@PathVariable Long id,
                                                        @RequestBody @Valid SedeRequest request) {
        return ResponseEntity.ok(sedeService.actualizarSede(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactivar sede (ADMIN)")
    public ResponseEntity<Void> eliminarSede(@PathVariable Long id) {
        sedeService.eliminarSede(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/asignar-operador")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Asignar operador a sede (ADMIN)")
    public ResponseEntity<Map<String, String>> asignarOperador(@RequestBody @Valid AsociarOperadorSedeRequest request) {
        sedeService.asociarOperador(request);
        return ResponseEntity.ok(Map.of("message", "Operador asignado a la sede exitosamente"));
    }
}
