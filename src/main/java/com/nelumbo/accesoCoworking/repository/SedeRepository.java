package com.nelumbo.accesoCoworking.repository;

import com.nelumbo.accesoCoworking.entity.Sede;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SedeRepository extends JpaRepository<Sede, Long> {
    List<Sede> findByActivaTrue();
}
