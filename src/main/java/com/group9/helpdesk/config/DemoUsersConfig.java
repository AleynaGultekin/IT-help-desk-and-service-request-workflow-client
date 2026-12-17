package com.group9.helpdesk.config;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class DemoUsersConfig {

    /** Ids of the demo users until users are stored in the database (HD-101). */
    public static final Map<String, Long> DEMO_USER_IDS =
            Map.of("requester", 1L, "technician", 2L, "manager", 3L);

    @Bean
    UserDetailsService demoUsers(
            @Value("${helpdesk.demo-users.requester-password}") String requesterPassword,
            @Value("${helpdesk.demo-users.technician-password}") String technicianPassword,
            @Value("${helpdesk.demo-users.manager-password}") String managerPassword) {
        PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        return new InMemoryUserDetailsManager(
                User.withUsername("requester").password(encoder.encode(requesterPassword))
                        .roles("REQUESTER").build(),
                User.withUsername("technician").password(encoder.encode(technicianPassword))
                        .roles("TECHNICIAN").build(),
                User.withUsername("manager").password(encoder.encode(managerPassword))
                        .roles("MANAGER").build());
    }
}
