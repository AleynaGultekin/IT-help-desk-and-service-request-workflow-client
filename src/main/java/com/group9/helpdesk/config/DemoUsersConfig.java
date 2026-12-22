package com.group9.helpdesk.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class DemoUsersConfig {

    /** Ids of the demo users until users are stored in the database (HD-101); technician2 is optional (HD-145). */
    public static final Map<String, Long> DEMO_USER_IDS =
            Map.of("requester", 1L, "technician", 2L, "manager", 3L, "technician2", 4L);

    @Bean
    UserDetailsService demoUsers(
            @Value("${helpdesk.demo-users.requester-password}") String requesterPassword,
            @Value("${helpdesk.demo-users.technician-password}") String technicianPassword,
            @Value("${helpdesk.demo-users.manager-password}") String managerPassword,
            @Value("${helpdesk.demo-users.technician2-password:}") String technician2Password) {
        PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        List<UserDetails> users = new ArrayList<>(List.of(
                User.withUsername("requester").password(encoder.encode(requesterPassword))
                        .roles("REQUESTER").build(),
                User.withUsername("technician").password(encoder.encode(technicianPassword))
                        .roles("TECHNICIAN").build(),
                User.withUsername("manager").password(encoder.encode(managerPassword))
                        .roles("MANAGER").build()));
        if (!technician2Password.isBlank()) {
            users.add(User.withUsername("technician2").password(encoder.encode(technician2Password))
                    .roles("TECHNICIAN").build());
        }
        return new InMemoryUserDetailsManager(users);
    }
}
