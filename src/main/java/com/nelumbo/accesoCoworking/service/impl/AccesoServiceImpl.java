package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.dto.AccesoResponse;
import com.nelumbo.accesoCoworking.dto.IngresoRequest;
import com.nelumbo.accesoCoworking.dto.SalidaRequest;
import com.nelumbo.accesoCoworking.dto.SalidaResponse;
import com.nelumbo.accesoCoworking.entity.RegistroAcceso;
import com.nelumbo.accesoCoworking.entity.Sede;
import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.enums.AccessStatus;
import com.nelumbo.accesoCoworking.exception.CapacidadExcedidaException;
import com.nelumbo.accesoCoworking.exception.IngresoActivoException;
import com.nelumbo.accesoCoworking.exception.ResourceNotFoundException;
import com.nelumbo.accesoCoworking.exception.ServiceUnavailableException;
import com.nelumbo.accesoCoworking.exception.SinIngresoActivoException;
import com.nelumbo.accesoCoworking.exception.UnauthorizedException;
import com.nelumbo.accesoCoworking.repository.OperadorSedeRepository;
import com.nelumbo.accesoCoworking.repository.RegistroAccesoRepository;
import com.nelumbo.accesoCoworking.repository.SedeRepository;
import com.nelumbo.accesoCoworking.repository.UsuarioRepository;
import com.nelumbo.accesoCoworking.service.AccesoMapper;
import com.nelumbo.accesoCoworking.service.AccesoService;
import com.nelumbo.accesoCoworking.service.CuponService;
import com.nelumbo.accesoCoworking.service.NotificacionService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AccesoServiceImpl implements AccesoService {

    private final RegistroAccesoRepository registroAccesoRepository;
    private final SedeRepository sedeRepository;
    private final UsuarioRepository usuarioRepository;
    private final OperadorSedeRepository operadorSedeRepository;
    private final CuponService cuponService;
    private final NotificacionService notificacionService;
    private final AccesoMapper accesoMapper;

    @Override
    @CircuitBreaker(name = "acceso", fallbackMethod = "registrarIngresoFallback")
    public AccesoResponse registrarIngreso(IngresoRequest request, String emailOperador) {
        log.info("[ACCESO] Ingreso doc={} sede={} operador={}", request.getDocumentoPersona(), request.getSedeId(), emailOperador);

        Usuario operador = usuarioRepository.findByEmail(emailOperador)
                .orElseThrow(() -> new ResourceNotFoundException("Operador no encontrado"));
        Sede sede = sedeRepository.findById(request.getSedeId())
                .orElseThrow(() -> new ResourceNotFoundException("Sede no encontrada"));

        if (!operadorSedeRepository.existsByUsuarioIdAndSedeId(operador.getId(), sede.getId())) {
            throw new UnauthorizedException("No tienes asignación para operar en esta sede");
        }

        if (registroAccesoRepository.findByDocumentoPersonaAndEstado(
                request.getDocumentoPersona(), AccessStatus.ACTIVO).isPresent()) {
            throw new IngresoActivoException(
                    "El documento " + request.getDocumentoPersona() + " ya tiene un ingreso activo");
        }

        long ocupacion = registroAccesoRepository.countBySedeIdAndEstado(sede.getId(), AccessStatus.ACTIVO);
        if (ocupacion >= sede.getCapacidadMaxima()) {
            throw new CapacidadExcedidaException(
                    "La sede '" + sede.getNombre() + "' ha alcanzado su capacidad máxima");
        }

        RegistroAcceso registro = RegistroAcceso.builder()
                .documentoPersona(request.getDocumentoPersona())
                .nombrePersona(request.getNombrePersona())
                .emailPersona(request.getEmailPersona())
                .sede(sede)
                .operadorIngreso(operador)
                .fechaIngreso(LocalDateTime.now())
                .estado(AccessStatus.ACTIVO)
                .build();

        AccesoResponse response = accesoMapper.toResponse(registroAccesoRepository.save(registro));
        log.info("[ACCESO] Ingreso registrado id={} doc={}", response.getId(), request.getDocumentoPersona());
        return response;
    }

    public AccesoResponse registrarIngresoFallback(IngresoRequest request, String emailOperador, Exception ex) {
        log.error("[CB-OPEN] Servicio de acceso no disponible para doc={}: {}", request.getDocumentoPersona(), ex.getMessage());
        throw new ServiceUnavailableException("El servicio de acceso no está disponible temporalmente. Intente más tarde.");
    }

    @Override
    public SalidaResponse registrarSalida(SalidaRequest request, String emailOperador) {
        log.info("[ACCESO] Salida doc={} sede={} operador={}", request.getDocumentoPersona(), request.getSedeId(), emailOperador);

        Usuario operador = usuarioRepository.findByEmail(emailOperador)
                .orElseThrow(() -> new ResourceNotFoundException("Operador no encontrado"));

        RegistroAcceso registro = registroAccesoRepository
                .findByDocumentoPersonaAndSedeIdAndEstado(
                        request.getDocumentoPersona(), request.getSedeId(), AccessStatus.ACTIVO)
                .orElseThrow(() -> new SinIngresoActivoException(
                        "No hay ingreso activo para el documento " + request.getDocumentoPersona() + " en esta sede"));

        LocalDateTime salida = LocalDateTime.now();
        registro.setFechaSalida(salida);
        registro.setOperadorSalida(operador);

        double horas = Duration.between(registro.getFechaIngreso(), salida).toMinutes() / 60.0;
        registro.setTiempoHoras(horas);

        BigDecimal valor = registro.getSede().getCostoPorHora().multiply(BigDecimal.valueOf(horas));
        registro.setValorPagar(valor);
        registro.setEstado(AccessStatus.FINALIZADO);
        registroAccesoRepository.save(registro);

        double totalHoras = registroAccesoRepository.sumHorasByDocumentoAndSede(
                request.getDocumentoPersona(), request.getSedeId(), AccessStatus.FINALIZADO);
        if (totalHoras > 20 && !cuponService.tieneCupon(request.getDocumentoPersona(), request.getSedeId())) {
            log.info("[ACCESO] Generando cupón fidelidad para doc={} totalHoras={}", request.getDocumentoPersona(), totalHoras);
            cuponService.generarCupon(request.getDocumentoPersona(), registro.getSede());
            notificacionService.enviarNotificacion(
                    registro.getEmailPersona(),
                    request.getDocumentoPersona(),
                    "¡Felicitaciones! Has acumulado más de 20 horas en nuestra sede. ¡Tienes un cupón de fidelidad!",
                    registro.getSede().getNombre());
        }

        log.info("[ACCESO] Salida registrada doc={} horas={} valor={}", request.getDocumentoPersona(), horas, valor);
        return mapToSalidaResponse(registro);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccesoResponse> personasEnSede(String emailOperador) {
        Usuario operador = usuarioRepository.findByEmail(emailOperador)
                .orElseThrow(() -> new ResourceNotFoundException("Operador no encontrado"));

        return operadorSedeRepository.findByUsuarioId(operador.getId()).stream()
                .flatMap(os -> registroAccesoRepository
                        .findBySedeIdAndEstado(os.getSede().getId(), AccessStatus.ACTIVO).stream())
                .map(accesoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccesoResponse> historial(String emailOperador, String rol) {
        if ("ROLE_ADMIN".equals(rol)) {
            return registroAccesoRepository.findAll().stream()
                    .map(accesoMapper::toResponse)
                    .toList();
        }

        Usuario operador = usuarioRepository.findByEmail(emailOperador)
                .orElseThrow(() -> new ResourceNotFoundException("Operador no encontrado"));

        return operadorSedeRepository.findByUsuarioId(operador.getId()).stream()
                .flatMap(os -> registroAccesoRepository.findBySedeId(os.getSede().getId()).stream())
                .map(accesoMapper::toResponse)
                .toList();
    }

    private SalidaResponse mapToSalidaResponse(RegistroAcceso r) {
        return SalidaResponse.builder()
                .id(r.getId())
                .documentoPersona(r.getDocumentoPersona())
                .nombrePersona(r.getNombrePersona())
                .fechaIngreso(r.getFechaIngreso())
                .fechaSalida(r.getFechaSalida())
                .tiempoHoras(r.getTiempoHoras())
                .valorPagar(r.getValorPagar())
                .estado(r.getEstado().name())
                .build();
    }
}
