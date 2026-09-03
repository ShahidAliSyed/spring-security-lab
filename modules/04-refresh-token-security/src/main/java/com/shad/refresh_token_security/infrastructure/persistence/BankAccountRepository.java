package com.shad.refresh_token_security.infrastructure.persistence;

import com.shad.refresh_token_security.domain.model.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    Optional<BankAccount> findByUserEmailIgnoreCase(String email);
}
