package com.nelumbo.accesoCoworking.config;

import com.nelumbo.accesoCoworking.service.CuponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CuponScheduler {

    private final CuponService cuponService;

    @Scheduled(cron = "0 0 0 * * *")
    public void expirarCupones() {
        log.info("Ejecutando tarea programada: expiración de cupones vencidos...");
        cuponService.expirarCupones();
        log.info("Tarea de expiración de cupones completada.");
    }
}
