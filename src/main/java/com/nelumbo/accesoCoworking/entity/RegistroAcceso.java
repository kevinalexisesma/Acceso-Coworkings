package com.nelumbo.accesoCoworking.entity;

import com.nelumbo.accesoCoworking.enums.AccessStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "registros_acceso")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroAcceso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String documentoPersona;

    @Column(nullable = false)
    private String nombrePersona;

    @Column(nullable = false)
    private String emailPersona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sede_id", nullable = false)
    private Sede sede;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operador_ingreso_id", nullable = false)
    private Usuario operadorIngreso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operador_salida_id")
    private Usuario operadorSalida;

    @Column(nullable = false)
    private LocalDateTime fechaIngreso;

    private LocalDateTime fechaSalida;

    private Double tiempoHoras;

    @Column(precision = 10, scale = 2)
    private BigDecimal valorPagar;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccessStatus estado;
}
