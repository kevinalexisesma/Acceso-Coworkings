package com.nelumbo.accesoCoworking.repository;

import com.nelumbo.accesoCoworking.entity.RegistroAcceso;
import com.nelumbo.accesoCoworking.enums.AccessStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RegistroAccesoRepository extends JpaRepository<RegistroAcceso, Long> {

    Optional<RegistroAcceso> findByDocumentoPersonaAndEstado(String documentoPersona, AccessStatus estado);

    Optional<RegistroAcceso> findByDocumentoPersonaAndSedeIdAndEstado(String documentoPersona, Long sedeId, AccessStatus estado);

    long countBySedeIdAndEstado(Long sedeId, AccessStatus estado);

    List<RegistroAcceso> findBySedeIdAndEstado(Long sedeId, AccessStatus estado);

    List<RegistroAcceso> findBySedeId(Long sedeId);

    // Suma de horas finalizadas por persona en una sede (para fidelidad)
    @Query("SELECT COALESCE(SUM(r.tiempoHoras), 0.0) FROM RegistroAcceso r " +
           "WHERE r.documentoPersona = :documento AND r.sede.id = :sedeId AND r.estado = :estado")
    Double sumHorasByDocumentoAndSede(@Param("documento") String documento,
                                      @Param("sedeId") Long sedeId,
                                      @Param("estado") AccessStatus estado);

    // Ingresos económicos por sede y rango de fechas
    @Query("SELECT COALESCE(SUM(r.valorPagar), 0) FROM RegistroAcceso r " +
           "WHERE r.sede.id = :sedeId AND r.fechaIngreso BETWEEN :from AND :to AND r.estado = :estado")
    BigDecimal sumValorPagarBySedeAndPeriodo(@Param("sedeId") Long sedeId,
                                             @Param("from") LocalDateTime from,
                                             @Param("to") LocalDateTime to,
                                             @Param("estado") AccessStatus estado);

    // Top 10 personas con más ingresos (global)
    @Query("SELECT r.documentoPersona, r.nombrePersona, COUNT(r) as total FROM RegistroAcceso r " +
           "GROUP BY r.documentoPersona, r.nombrePersona ORDER BY total DESC")
    List<Object[]> findTopPersonasGlobal(Pageable pageable);

    // Top 10 personas por sede
    @Query("SELECT r.documentoPersona, r.nombrePersona, COUNT(r) as total FROM RegistroAcceso r " +
           "WHERE r.sede.id = :sedeId GROUP BY r.documentoPersona, r.nombrePersona ORDER BY total DESC")
    List<Object[]> findTopPersonasBySede(@Param("sedeId") Long sedeId, Pageable pageable);

    // Personas cuyo primer ingreso fue hoy
    @Query("SELECT r FROM RegistroAcceso r WHERE r.fechaIngreso >= :startOfDay " +
           "AND r.documentoPersona NOT IN " +
           "(SELECT r2.documentoPersona FROM RegistroAcceso r2 WHERE r2.fechaIngreso < :startOfDay)")
    List<RegistroAcceso> findPrimerIngreso(@Param("startOfDay") LocalDateTime startOfDay);

    // Top 3 operadores por registros en semana
    @Query("SELECT r.operadorIngreso.id, r.operadorIngreso.nombre, COUNT(r) as total FROM RegistroAcceso r " +
           "WHERE r.fechaIngreso BETWEEN :from AND :to " +
           "GROUP BY r.operadorIngreso.id, r.operadorIngreso.nombre ORDER BY total DESC")
    List<Object[]> findTopOperadoresByWeek(@Param("from") LocalDateTime from,
                                           @Param("to") LocalDateTime to,
                                           Pageable pageable);

    // Top 3 sedes por facturación semanal
    @Query("SELECT r.sede.id, r.sede.nombre, COALESCE(SUM(r.valorPagar), 0) as total FROM RegistroAcceso r " +
           "WHERE r.fechaIngreso BETWEEN :from AND :to AND r.estado = :estado " +
           "GROUP BY r.sede.id, r.sede.nombre ORDER BY total DESC")
    List<Object[]> findTopSedesByFacturacion(@Param("from") LocalDateTime from,
                                             @Param("to") LocalDateTime to,
                                             @Param("estado") AccessStatus estado,
                                             Pageable pageable);
}
