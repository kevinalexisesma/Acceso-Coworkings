package com.nelumbo.accesoCoworking.config;

import com.nelumbo.accesoCoworking.service.CuponService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CuponSchedulerTest {

    @Mock
    private CuponService cuponService;

    @InjectMocks
    private CuponScheduler cuponScheduler;

    @Test
    void expirarCupones_llamaCuponServiceExpirarCupones() {
        cuponScheduler.expirarCupones();
        verify(cuponService).expirarCupones();
    }
}
