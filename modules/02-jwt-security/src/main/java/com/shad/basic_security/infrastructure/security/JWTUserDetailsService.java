package com.shad.basic_security.infrastructure.security;

import com.shad.basic_security.infrastructure.persistence.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class JWTUserDetailsService implements UserDetailsService {
    @Autowired
    private UsersRepository repository;

    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var user = repository.findByEmailIgnoreCase(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        String role = user.getRole();
        if (role != null && role.startsWith("ROLE_")) {
            role = role.substring(5);
        }
        return User.withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(role)
                .disabled(!user.isEnabled()).build();
    }
}