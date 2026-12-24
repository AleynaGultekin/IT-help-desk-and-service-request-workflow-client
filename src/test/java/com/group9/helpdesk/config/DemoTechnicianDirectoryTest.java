package com.group9.helpdesk.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/** SR-7: only demo users with the Technician role are technicians (DEF-7, HD-163). */
class DemoTechnicianDirectoryTest {

    private final DemoTechnicianDirectory directory = new DemoTechnicianDirectory(new InMemoryUserDetailsManager(
            User.withUsername("requester").password("{noop}x").roles("REQUESTER").build(),
            User.withUsername("technician").password("{noop}x").roles("TECHNICIAN").build(),
            User.withUsername("manager").password("{noop}x").roles("MANAGER").build()));

    @Test
    void theRequesterIsNotATechnician() {
        // Given: requester has id 1 in DEMO_USER_IDS and the Requester role
        // When / Then
        assertThat(directory.isTechnician(1L)).isFalse();
    }
}
