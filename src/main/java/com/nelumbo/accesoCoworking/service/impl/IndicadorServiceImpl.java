package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.dto.*;
import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.enums.AccessStatus;
import com.nelumbo.accesoCoworking.exception.ResourceNotFoundException;
import com.nelumbo.accesoCoworking.repository.OperadorSedeRepository;
import com.nelumbo.accesoCoworking.repository.RegistroAccesoRepository;
import com.nelumbo.accesoCoworking.repository.UsuarioRepository;
import com.nelumbo.accesoCoworking.service.AccesoMapper;
import com.nelumbo.accesoCoworking.service.IndicadorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IndicadorServiceImpl implements IndicadorService {

    private final RegistroAccesoRepository registroAccesoRepository;
    private final OperadorSedeRepository operadorSedeRepository;
    private final UsuarioRepository usuarioRepository;
    private final AccesoMapper accesoMapper;

    @Override
    public List<PersonaIngresoDto> top10PersonasGlobal() {
        Pageable top10 = PageRequest.of(0, 10);
        return registroAccesoRepository.findTopPersonasGlobal(top10).stream()
                .map(row -> PersonaIngresoDto.builder()
                        .documentoPersona((String) row[0])
                        .nombrePersona((String) row[1])
                        .totalIngresos((Long) row[2])
                        .build())
                .toList();
    }

    @Override
    public List<PersonaIngresoDto> top10PersonasBySede(Long sedeId) {
        Pageable top10 = PageRequest.of(0, 10);
        return registroAccesoRepository.findTopPersonasBySede(sedeId, top10).stream()
                .map(row -> PersonaIngresoDto.builder()
                        .documentoPersona((String) row[0])
                        .nombrePersona((String) row[1])
                        .totalIngresos((Long) row[2])
                        .build())
                .toList();
    }

    @Override
    public List<AccesoResponse> primerIngreso() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        return registroAccesoRepository.findPrimerIngreso(startOfDay).stream()
                .map(accesoMapper::toResponse)
                .toList();
    }

    @Override
    public IngresosEconomicosDto ingresosEconomicos(String emailOperador, String periodo) {
        Usuario operador = usuarioRepository.findByEmail(emailOperador)
                .orElseThrow(() -> new ResourceNotFoundException("Operador no encontrado"));

        LocalDateTime[] rango = calcularRango(periodo);

        BigDecimal total = operadorSedeRepository.findByUsuarioId(operador.getId()).stream()
                .map(os -> registroAccesoRepository.sumValorPagarBySedeAndPeriodo(
                        os.getSede().getId(), rango[0], rango[1], AccessStatus.FINALIZADO))
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return IngresosEconomicosDto.builder()
                .periodo(periodo)
                .totalFacturado(total)
                .build();
    }

    @Override
    public List<OperadorActividadDto> top3OperadoresSemana() {
        LocalDateTime[] rango = calcularRango("semana");
        Pageable top3 = PageRequest.of(0, 3);
        return registroAccesoRepository.findTopOperadoresByWeek(rango[0], rango[1], top3).stream()
                .map(row -> OperadorActividadDto.builder()
                        .operadorId((Long) row[0])
                        .operadorNombre((String) row[1])
                        .totalRegistros((Long) row[2])
                        .build())
                .toList();
    }

    @Override
    public List<SedeFacturacionDto> top3SedesFacturacion() {
        LocalDateTime[] rango = calcularRango("semana");
        Pageable top3 = PageRequest.of(0, 3);
        return registroAccesoRepository.findTopSedesByFacturacion(rango[0], rango[1], AccessStatus.FINALIZADO, top3).stream()
                .map(row -> SedeFacturacionDto.builder()
                        .sedeId((Long) row[0])
                        .sedeNombre((String) row[1])
                        .totalFacturado((BigDecimal) row[2])
                        .build())
                .toList();
    }

    private LocalDateTime[] calcularRango(String periodo) {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime desde = switch (periodo.toLowerCase()) {
            case "hoy"    -> LocalDate.now().atStartOfDay();
            case "semana" -> LocalDate.now().with(DayOfWeek.MONDAY).atStartOfDay();
            case "mes"    -> LocalDate.now().withDayOfMonth(1).atStartOfDay();
            case "anio"   -> LocalDate.now().withDayOfYear(1).atStartOfDay();
            default       -> LocalDate.now().atStartOfDay();
        };
        return new LocalDateTime[]{desde, ahora};
    }
}
