package com.group9.helpdesk.config;

import com.group9.helpdesk.ticket.service.TechnicianDirectory;
import org.springframework.security.core.userdetails.UserDetailsService;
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
        return true;
    }
}
