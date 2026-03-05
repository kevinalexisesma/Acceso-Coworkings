package com.nelumbo.accesoCoworking.repository;

import com.nelumbo.accesoCoworking.entity.Cupon;
import com.nelumbo.accesoCoworking.enums.CouponStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface CuponRepository extends JpaRepository<Cupon, Long> {
    boolean existsByDocumentoPersonaAndSedeId(String documentoPersona, Long sedeId);
    List<Cupon> findByEstadoAndFechaVencimientoBefore(CouponStatus estado, LocalDate fecha);
    List<Cupon> findByDocumentoPersona(String documentoPersona);
}
