package com.shad.basic_security.presentation.rest;

import com.shad.basic_security.application.AdminAccessReviewApplicationService;
import com.shad.basic_security.application.AdminAccessReviewResponse;
import com.shad.basic_security.application.DisableAccountRequest;
import com.shad.basic_security.application.DisableAccountResponse;
import com.shad.basic_security.application.DisableAccountApplicationService;
import com.shad.basic_security.application.DisabledAccountsReviewApplicationService;
import com.shad.basic_security.application.DisabledAccountsReviewResponse;
import com.shad.basic_security.application.LoginApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class BasicSecurityController {

    private final LoginApplicationService loginApplicationService;
    private final AdminAccessReviewApplicationService adminAccessReviewApplicationService;
    private final DisabledAccountsReviewApplicationService disabledAccountsReviewApplicationService;
    private final DisableAccountApplicationService disableAccountApplicationService;

    public BasicSecurityController(
            LoginApplicationService loginApplicationService,
            AdminAccessReviewApplicationService adminAccessReviewApplicationService,
            DisabledAccountsReviewApplicationService disabledAccountsReviewApplicationService,
            DisableAccountApplicationService disableAccountApplicationService
    ) {
        this.loginApplicationService = loginApplicationService;
        this.adminAccessReviewApplicationService = adminAccessReviewApplicationService;
        this.disabledAccountsReviewApplicationService = disabledAccountsReviewApplicationService;
        this.disableAccountApplicationService = disableAccountApplicationService;
    }

    /**
     * Login endpoint for Basic Auth authentication.
     * Spring Security populates the Authentication object automatically from HTTP Basic credentials.
     * The email used in the credentials becomes the authenticated username, and we simply pass it
     * to the application service for a business-level login response.
     */
    @PostMapping("/login")
    public ResponseEntity<String> login(Authentication authentication) {
        return ResponseEntity.ok(loginApplicationService.login(authentication.getName()));
    }

    /**
     * Read-only admin dashboard endpoint.
     * This method is protected at the HTTP layer by the admin URL rule and can also be guarded by
     * method-level checks if needed. It returns overall user statistics for the admin user who asked.
     */
    @GetMapping("/admin/access-review")
    public ResponseEntity<AdminAccessReviewResponse> getAccessReview(Authentication authentication) {
        return ResponseEntity.ok(adminAccessReviewApplicationService.getAccessReview(authentication.getName()));
    }

    /**
     * Returns all currently disabled accounts for review.
     * The method-level annotation ensures that only users with the ADMIN role can call this endpoint,
     * even if a route-based check is bypassed or additional business conditions are introduced later.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/support/disabled-accounts")
    public ResponseEntity<DisabledAccountsReviewResponse> getDisabledAccountsReview(Authentication authentication) {
        return ResponseEntity.ok(disabledAccountsReviewApplicationService.getDisabledAccountsReview(authentication.getName()));
    }

    /**
     * Administrative action to disable a user account.
     * The request contains the target email. We pass both the target email and the admin who is
     * performing the action into the service so the business logic can decide whether the action is
     * valid, already done, or impossible because the user does not exist.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/disable-account")
    public ResponseEntity<DisableAccountResponse> disableAccount(@RequestBody DisableAccountRequest request,
                                                                 Authentication authentication) {
        return ResponseEntity.ok(disableAccountApplicationService.disableAccount(request.email(), authentication.getName()));
    }
}
