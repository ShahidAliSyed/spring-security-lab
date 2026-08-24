package com.shad.basic_security.infrastructure.config;

import com.shad.basic_security.infrastructure.dto.Users;
import com.shad.basic_security.infrastructure.persistence.UsersRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@EnableMethodSecurity
@Configuration
public class SecurityConfiguration {

    private final UsersRepository usersRepository;

    public SecurityConfiguration(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }

    /**
     * Defines the flow of all HTTP requests.
     * - admin URLs are protected by a role check
     * - every other endpoint must be authenticated
     * - Basic Auth is used as the authentication mechanism
     */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/users/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    /**
     * This is the main authentication bridge between the database and Spring Security.
     * When a request contains Basic Auth credentials, Spring calls this method with the email
     * entered by the client. We search the database for that user, convert the entity to a
     * Spring Security UserDetails object, and return it so Spring can validate the password.
     */
    @Bean
    UserDetailsService userDetailsService() {
        return email -> usersRepository.findByEmail(email)
                .map(this::toUserDetails)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    /**
     * Converts the JPA Users entity into a Spring Security user object that contains:
     * - username
     * - encoded password
     * - account enabled/disabled status
     * - role/authority list
     */
    private UserDetails toUserDetails(Users user) {
        List<SimpleGrantedAuthority> authorities = user.getRole() == null || user.getRole().isBlank()
                ? List.of()
                : List.of(new SimpleGrantedAuthority(toAuthority(user.getRole())));

        return User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .disabled(!user.isEnabled())
                .authorities(authorities)
                .build();
    }

    /**
     * Spring Security roles are stored as authorities like ROLE_ADMIN.
     * The database may contain values such as ADMIN, so we normalize them here.
     */
    private String toAuthority(String role) {
        return role.startsWith("ROLE_") ? role : "ROLE_" + role;
    }

    /**
     * BCrypt is used to hash and match passwords safely.
     * Each password stored in the database must be encoded with this algorithm.
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
