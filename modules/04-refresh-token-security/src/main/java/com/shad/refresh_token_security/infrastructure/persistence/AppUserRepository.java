package com.shad.refresh_token_security.infrastructure.persistence;

import com.shad.refresh_token_security.domain.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<Users, Long> {
    Optional<Users> findByEmailIgnoreCase(String email);
}
