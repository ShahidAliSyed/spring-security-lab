package com.shad.basic_security.application;

import com.shad.basic_security.domain.service.AdminAuthenticationService;
import org.springframework.stereotype.Service;

@Service
public class LoginApplicationService {

    private final AdminAuthenticationService adminAuthenticationService;

    public LoginApplicationService(AdminAuthenticationService adminAuthenticationService) {
        this.adminAuthenticationService = adminAuthenticationService;
    }

    /**
     * Handles the business-level login result after Spring Security has already authenticated the user.
     * The actual credential validation happens earlier in the security pipeline. This method is simply a
     * thin application-layer callback that returns a meaningful response message for the logged-in user.
     */
    public String login(String userEmail) {
        return adminAuthenticationService.login(userEmail);
    }
}
