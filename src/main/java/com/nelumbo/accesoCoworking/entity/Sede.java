package com.nelumbo.accesoCoworking.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "sedes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sede {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String direccion;

    @Column(nullable = false)
    private Integer capacidadMaxima;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal costoPorHora;

    @Builder.Default
    private Boolean activa = true;
}
