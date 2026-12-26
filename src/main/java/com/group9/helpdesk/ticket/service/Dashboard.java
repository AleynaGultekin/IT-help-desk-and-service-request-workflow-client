package com.group9.helpdesk.ticket.service;

import java.util.List;

/** The three dashboard lists (HD-128, D18, SR-12, SR-23). */
public record Dashboard(List<DashboardTicket> open, List<DashboardTicket> overdue, List<DashboardTicket> escalated) {
}
