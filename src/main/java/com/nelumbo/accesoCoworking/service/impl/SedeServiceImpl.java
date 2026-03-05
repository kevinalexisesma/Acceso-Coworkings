package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.dto.AsociarOperadorSedeRequest;
import com.nelumbo.accesoCoworking.dto.SedeRequest;
import com.nelumbo.accesoCoworking.dto.SedeResponse;
import com.nelumbo.accesoCoworking.entity.OperadorSede;
import com.nelumbo.accesoCoworking.entity.Sede;
import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.enums.AccessStatus;
import com.nelumbo.accesoCoworking.enums.Role;
import com.nelumbo.accesoCoworking.exception.BadRequestException;
import com.nelumbo.accesoCoworking.exception.ResourceNotFoundException;
import com.nelumbo.accesoCoworking.repository.OperadorSedeRepository;
import com.nelumbo.accesoCoworking.repository.RegistroAccesoRepository;
import com.nelumbo.accesoCoworking.repository.SedeRepository;
import com.nelumbo.accesoCoworking.repository.UsuarioRepository;
import com.nelumbo.accesoCoworking.service.SedeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SedeServiceImpl implements SedeService {

    private final SedeRepository sedeRepository;
    private final UsuarioRepository usuarioRepository;
    private final OperadorSedeRepository operadorSedeRepository;
    private final RegistroAccesoRepository registroAccesoRepository;

    @Override
    public SedeResponse crearSede(SedeRequest request) {
        Sede sede = Sede.builder()
                .nombre(request.getNombre())
                .direccion(request.getDireccion())
                .capacidadMaxima(request.getCapacidadMaxima())
                .costoPorHora(request.getCostoPorHora())
                .activa(true)
                .build();
        return mapToResponse(sedeRepository.save(sede));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SedeResponse> listarSedes() {
        return sedeRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SedeResponse obtenerSede(Long id) {
        return mapToResponse(sedeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada con id: " + id)));
    }

    @Override
    public SedeResponse actualizarSede(Long id, SedeRequest request) {
        Sede sede = sedeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada con id: " + id));
        sede.setNombre(request.getNombre());
        sede.setDireccion(request.getDireccion());
        sede.setCapacidadMaxima(request.getCapacidadMaxima());
        sede.setCostoPorHora(request.getCostoPorHora());
        return mapToResponse(sedeRepository.save(sede));
    }

    @Override
    public void eliminarSede(Long id) {
        Sede sede = sedeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada con id: " + id));
        sede.setActiva(false);
        sedeRepository.save(sede);
    }

    @Override
    public void asociarOperador(AsociarOperadorSedeRequest request) {
        Usuario usuario = usuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        if (usuario.getRole() != Role.OPERADOR) {
            throw new BadRequestException("El usuario debe tener rol OPERADOR");
        }
        Sede sede = sedeRepository.findById(request.getSedeId())
                .orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada"));
        if (operadorSedeRepository.existsByUsuarioIdAndSedeId(request.getUsuarioId(), request.getSedeId())) {
            throw new BadRequestException("El operador ya está asignado a esta sede");
        }
        operadorSedeRepository.save(OperadorSede.builder()
                .usuario(usuario)
                .sede(sede)
                .build());
    }

    private SedeResponse mapToResponse(Sede sede) {
        long ocupacion = registroAccesoRepository.countBySedeIdAndEstado(sede.getId(), AccessStatus.ACTIVO);
        return SedeResponse.builder()
                .id(sede.getId())
                .nombre(sede.getNombre())
                .direccion(sede.getDireccion())
                .capacidadMaxima(sede.getCapacidadMaxima())
                .costoPorHora(sede.getCostoPorHora())
                .activa(sede.getActiva())
                .ocupacionActual(ocupacion)
                .build();
    }
}
