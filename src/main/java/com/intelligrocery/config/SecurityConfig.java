package com.intelligrocery.config;

import com.intelligrocery.entity.AppUser;
import com.intelligrocery.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

/**
 * Spring Security configuration implementing Role-Based Access Control (RBAC).
 * <p>
 * Uses HTTP Basic Auth for simplicity; production systems should use JWT.
 * Method-level security (@PreAuthorize) is enabled for fine-grained access control.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final AppUserRepository appUserRepository;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers(HttpMethod.GET,  "/v1/products/**").permitAll()
                .requestMatchers(HttpMethod.GET,  "/v1/categories/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/v1/customers").permitAll()
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                // All others require authentication (fine-grained via @PreAuthorize)
                .anyRequest().authenticated()
            )
            .httpBasic(basic -> {});   // HTTP Basic – swap for JWT in production

        return http.build();
    }

    /**
     * Loads users from the database for Spring Security authentication.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            AppUser user = appUserRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException(
                            "User not found: " + username));

            return new org.springframework.security.core.userdetails.User(
                    user.getUsername(),
                    user.getPassword(),
                    user.isEnabled(),
                    true, true, true,
                    List.of(new SimpleGrantedAuthority(user.getRole().name()))
            );
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
