package com.group9.helpdesk.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/tickets").hasRole("REQUESTER")
                .requestMatchers(HttpMethod.POST, "/api/tickets/*/assign").hasRole("MANAGER")
                .requestMatchers(HttpMethod.POST, "/api/tickets/*/start").hasRole("TECHNICIAN")
                .requestMatchers(HttpMethod.POST, "/api/tickets/*/resolve").hasRole("TECHNICIAN")
                .requestMatchers(HttpMethod.POST, "/api/tickets/*/reopen").hasAnyRole("REQUESTER", "MANAGER")
                .requestMatchers(HttpMethod.POST, "/api/tickets/*/priority").hasRole("MANAGER")
                .requestMatchers(HttpMethod.POST, "/api/tickets/*/hold").hasRole("TECHNICIAN")
                .requestMatchers(HttpMethod.POST, "/api/tickets/*/resume").hasRole("TECHNICIAN")
                .anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults())
            // Stateless REST API with HTTP Basic: no session cookie, so CSRF protection is not needed for /api/**
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));
        return http.build();
    }
}
