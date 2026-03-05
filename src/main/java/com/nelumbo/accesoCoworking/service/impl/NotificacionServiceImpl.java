package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.entity.NotificacionLog;
import com.nelumbo.accesoCoworking.repository.NotificacionLogRepository;
import com.nelumbo.accesoCoworking.service.NotificacionService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificacionServiceImpl implements NotificacionService {

    private final NotificacionLogRepository notificacionLogRepository;

    @Override
    @CircuitBreaker(name = "notificacion", fallbackMethod = "enviarNotificacionFallback")
    public void enviarNotificacion(String email, String documento, String mensaje, String sede) {
        log.info("[NOTIFICACION] Enviando a={} doc={} sede={}", email, documento, sede);

        NotificacionLog notifLog = NotificacionLog.builder()
                .email(email)
                .documento(documento)
                .mensaje(mensaje)
                .sede(sede)
                .fechaEnvio(LocalDateTime.now())
                .exitoso(true)
                .build();

        notificacionLogRepository.save(notifLog);
        log.info("[NOTIFICACION] Registrada exitosamente para doc={}", documento);
    }

    public void enviarNotificacionFallback(String email, String documento, String mensaje, String sede, Exception ex) {
        log.warn("[CB-OPEN] Notificacion en cola pendiente para {}: {}", email, ex.getMessage());

        NotificacionLog notifLog = NotificacionLog.builder()
                .email(email)
                .documento(documento)
                .mensaje(mensaje)
                .sede(sede)
                .fechaEnvio(LocalDateTime.now())
                .exitoso(false)
                .build();

        notificacionLogRepository.save(notifLog);
    }
}
