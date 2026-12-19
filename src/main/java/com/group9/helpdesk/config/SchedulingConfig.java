package com.group9.helpdesk.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Turns on scheduled jobs, such as the nightly auto-close (T10, SR-26). */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
