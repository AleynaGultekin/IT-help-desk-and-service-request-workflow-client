package com.group9.helpdesk.ticket.service;

import com.group9.helpdesk.ticket.domain.Priority;
import com.group9.helpdesk.ticket.domain.Status;
import java.time.Instant;

/** One ticket on the dashboard (HD-128, AC5). */
public record DashboardTicket(Long id, String title, Status status, Priority priority, Instant resolutionDeadline) {
}
