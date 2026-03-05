package com.nelumbo.accesoCoworking.repository;

import com.nelumbo.accesoCoworking.entity.OperadorSede;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OperadorSedeRepository extends JpaRepository<OperadorSede, Long> {
    List<OperadorSede> findByUsuarioId(Long usuarioId);
    List<OperadorSede> findBySedeId(Long sedeId);
    boolean existsByUsuarioIdAndSedeId(Long usuarioId, Long sedeId);
}
