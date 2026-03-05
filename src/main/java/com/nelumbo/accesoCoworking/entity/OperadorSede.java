package com.nelumbo.accesoCoworking.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "operadores_sedes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "sede_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OperadorSede {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sede_id", nullable = false)
    private Sede sede;
}
