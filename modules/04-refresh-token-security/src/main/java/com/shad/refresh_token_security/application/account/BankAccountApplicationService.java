package com.shad.refresh_token_security.application.account;

import com.shad.refresh_token_security.domain.model.BankAccount;
import com.shad.refresh_token_security.infrastructure.persistence.BankAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class BankAccountApplicationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BankAccountApplicationService.class);

    private final BankAccountRepository bankAccountRepository;

    public BankAccountApplicationService(BankAccountRepository bankAccountRepository) {
        this.bankAccountRepository = bankAccountRepository;
    }

    @Transactional(readOnly = true)
    public BankAccountDetailsResponse getMyAccountDetails(String authenticatedEmail) {
        // This endpoint represents a high-value banking API.
        // Only a valid access token should reach this method through the JWT filter.
        BankAccount account = bankAccountRepository.findByUserEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(() -> new AccessDeniedException("No bank account is mapped to the authenticated user."));

        LOGGER.info("Served bank account details for {} and account {}",
                authenticatedEmail, account.getAccountNumberMasked());

        return new BankAccountDetailsResponse(
                account.getUser().getEmail(),
                account.getUser().getUsername(),
                account.getAccountNumberMasked(),
                account.getAccountType(),
                account.getBalance(),
                account.getCurrencyCode(),
                "ACTIVE",
                Instant.now()
        );
    }
}
