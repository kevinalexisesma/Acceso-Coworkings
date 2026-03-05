package com.nelumbo.accesoCoworking.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificacionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String documento;

    @Column(nullable = false, length = 1000)
    private String mensaje;

    @Column(nullable = false)
    private String sede;

    @Column(nullable = false)
    private LocalDateTime fechaEnvio;

    @Column(nullable = false)
    private Boolean exitoso;
}
