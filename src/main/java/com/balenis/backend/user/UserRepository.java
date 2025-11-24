package com.balenis.backend.user;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    // Para búsqueda por nombre o email (para Admin)
    List<User> findByNombreContainingIgnoreCaseOrEmailContainingIgnoreCase(String nombre, String email);
}

