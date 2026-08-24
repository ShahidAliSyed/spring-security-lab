package com.shad.basic_security.infrastructure.persistence;

import com.shad.basic_security.infrastructure.dto.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Long> {
    /**
     * Finds the user by email because the application logs in using the email field as the username.
     */
    Optional<Users> findByEmail(String email);

    /**
     * Counts all users whose role matches the provided value, such as ADMIN or USER.
     */
    long countByRole(String role);

    /**
     * Counts all users whose account is inactive.
     */
    long countByEnabledFalse();

    /**
     * Returns disabled users in oldest-first order to support review and cleanup workflows.
     */
    List<Users> findByEnabledFalseOrderByCreatedAtAsc();
}
