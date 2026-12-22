package com.group9.helpdesk.acceptance;

import java.time.Instant;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Replaces the system clock with a movable one for the acceptance tests. */
@TestConfiguration(proxyBeanMethods = false)
class AcceptanceTestConfig {

    @Bean
    @Primary
    MutableClock testClock() {
        return new MutableClock(Instant.parse("2026-12-14T10:00:00Z"));
    }
}
