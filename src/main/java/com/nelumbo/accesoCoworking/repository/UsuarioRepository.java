package com.nelumbo.accesoCoworking.repository;

import com.nelumbo.accesoCoworking.entity.Usuario;
import com.nelumbo.accesoCoworking.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    List<Usuario> findByRole(Role role);
}
