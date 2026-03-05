package com.nelumbo.accesoCoworking.service.impl;

import com.nelumbo.accesoCoworking.entity.NotificacionLog;
import com.nelumbo.accesoCoworking.repository.NotificacionLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificacionServiceImplTest {

    @Mock
    private NotificacionLogRepository notificacionLogRepository;

    @InjectMocks
    private NotificacionServiceImpl notificacionService;

    @Test
    void enviarNotificacion_guardaLogDeNotificacion() {
        NotificacionLog logGuardado = NotificacionLog.builder()
                .id(1L).email("dest@mail.com").documento("DOC123")
                .mensaje("Mensaje de prueba").sede("Sede A").exitoso(true)
                .build();
        when(notificacionLogRepository.save(any())).thenReturn(logGuardado);

        notificacionService.enviarNotificacion("dest@mail.com", "DOC123", "Mensaje de prueba", "Sede A");

        ArgumentCaptor<NotificacionLog> captor = ArgumentCaptor.forClass(NotificacionLog.class);
        verify(notificacionLogRepository).save(captor.capture());

        NotificacionLog capturado = captor.getValue();
        assertThat(capturado.getEmail()).isEqualTo("dest@mail.com");
        assertThat(capturado.getDocumento()).isEqualTo("DOC123");
        assertThat(capturado.getMensaje()).isEqualTo("Mensaje de prueba");
        assertThat(capturado.getSede()).isEqualTo("Sede A");
        assertThat(capturado.getExitoso()).isTrue();
        assertThat(capturado.getFechaEnvio()).isNotNull();
    }

    @Test
    void enviarNotificacion_conDatosDistintos_guardaCorrectamente() {
        when(notificacionLogRepository.save(any())).thenReturn(new NotificacionLog());

        notificacionService.enviarNotificacion("otro@mail.com", "DOC999", "Otro mensaje", "Sede B");

        ArgumentCaptor<NotificacionLog> captor = ArgumentCaptor.forClass(NotificacionLog.class);
        verify(notificacionLogRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("otro@mail.com");
        assertThat(captor.getValue().getSede()).isEqualTo("Sede B");
    }
}
