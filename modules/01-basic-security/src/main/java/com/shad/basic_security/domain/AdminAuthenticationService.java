package com.shad.basic_security.domain;

import org.springframework.stereotype.Service;

@Service
public class AdminAuthenticationService {

    public String login(String userEmail) {
        return "login successful for " + userEmail;
    }
}
