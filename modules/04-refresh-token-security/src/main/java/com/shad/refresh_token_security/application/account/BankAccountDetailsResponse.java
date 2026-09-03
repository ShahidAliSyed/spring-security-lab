package com.shad.refresh_token_security.application.account;

import java.math.BigDecimal;
import java.time.Instant;

public record BankAccountDetailsResponse(
        String customerEmail,
        String customerName,
        String accountNumberMasked,
        String accountType,
        BigDecimal balance,
        String currencyCode,
        String status,
        Instant servedAt
) {
}
