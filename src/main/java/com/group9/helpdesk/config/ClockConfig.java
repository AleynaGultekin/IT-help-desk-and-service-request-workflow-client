package com.group9.helpdesk.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Single source of time for the application.
 * Code that needs the current time must inject this Clock
 * instead of calling LocalDateTime.now() / Instant.now() directly,
 * so that tests can replace it with a fixed or controllable clock.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
