package com.shad.basic_security.application;

import java.util.List;

public record DisabledAccountsReviewResponse(
        String requestedBy,
        long disabledAccountCount,
        List<DisabledAccountReviewItem> disabledAccounts) {
}
