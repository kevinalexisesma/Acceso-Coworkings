package com.nelumbo.accesoCoworking.service;

public interface NotificacionService {
    void enviarNotificacion(String email, String documento, String mensaje, String sede);
}
