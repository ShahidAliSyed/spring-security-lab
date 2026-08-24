package com.shad.basic_security.domain.service;

import org.springframework.stereotype.Service;

@Service
public class AdminAuthenticationService {

    public String login(String userEmail) {
        return "login successful for " + userEmail;
    }
}
