package com.group9.helpdesk.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import java.nio.charset.StandardCharsets;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    /** Role-denied 403 as a ProblemDetail (D1, HD-137); 401 keeps the HTTP Basic challenge for the browser login. */
    private static final String ROLE_DENIED_PROBLEM = "{\"type\":\"about:blank\",\"title\":\"Forbidden\","
            + "\"status\":403,\"detail\":\"Your role may not perform this action.\"}";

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
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .exceptionHandling(ex -> ex.accessDeniedHandler((request, response, denied) -> {
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
                    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                    response.getWriter().write(ROLE_DENIED_PROBLEM);
                }));
        return http.build();
    }
}
