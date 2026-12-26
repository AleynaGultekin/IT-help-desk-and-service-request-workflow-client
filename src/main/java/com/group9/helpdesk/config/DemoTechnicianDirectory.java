package com.group9.helpdesk.config;

import com.group9.helpdesk.ticket.service.TechnicianDirectory;
import java.util.Map;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

/** SR-7: technicians are the demo users with the Technician role (DEF-7, HD-163). */
@Component
public class DemoTechnicianDirectory implements TechnicianDirectory {

    private final UserDetailsService users;

    public DemoTechnicianDirectory(UserDetailsService users) {
        this.users = users;
    }

    @Override
    public boolean isTechnician(Long userId) {
        return DemoUsersConfig.DEMO_USER_IDS.entrySet().stream()
                .filter(entry -> entry.getValue().equals(userId))
                .map(Map.Entry::getKey)
                .findFirst()
                .map(this::hasTechnicianRole)
                .orElse(false);
    }

    private boolean hasTechnicianRole(String username) {
        try {
            return users.loadUserByUsername(username).getAuthorities().stream()
                    .anyMatch(authority -> "ROLE_TECHNICIAN".equals(authority.getAuthority()));
        } catch (UsernameNotFoundException notConfigured) {
            return false;
        }
    }
}
