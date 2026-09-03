package com.shad.refresh_token_security.presentation.rest;

import com.shad.refresh_token_security.application.account.BankAccountApplicationService;
import com.shad.refresh_token_security.application.account.BankAccountDetailsResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/banking")
public class BankAccountController {

    private final BankAccountApplicationService bankAccountApplicationService;

    public BankAccountController(BankAccountApplicationService bankAccountApplicationService) {
        this.bankAccountApplicationService = bankAccountApplicationService;
    }

    @GetMapping("/accounts/me")
    public ResponseEntity<BankAccountDetailsResponse> getMyAccount(Authentication authentication) {
        return ResponseEntity.ok(bankAccountApplicationService.getMyAccountDetails(authentication.getName()));
    }
}
