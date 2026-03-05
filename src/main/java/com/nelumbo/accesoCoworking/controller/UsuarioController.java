package com.nelumbo.accesoCoworking.controller;

import com.nelumbo.accesoCoworking.dto.CreateOperadorRequest;
import com.nelumbo.accesoCoworking.dto.UsuarioResponse;
import com.nelumbo.accesoCoworking.service.UsuarioService;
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

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios")
@SecurityRequirement(name = "Bearer Authentication")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping("/operador")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear operador (ADMIN)")
    public ResponseEntity<UsuarioResponse> crearOperador(@RequestBody @Valid CreateOperadorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crearOperador(request));
    }

    @GetMapping("/operadores")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar operadores (ADMIN)")
    public ResponseEntity<List<UsuarioResponse>> listarOperadores() {
        return ResponseEntity.ok(usuarioService.listarOperadores());
    }
}
