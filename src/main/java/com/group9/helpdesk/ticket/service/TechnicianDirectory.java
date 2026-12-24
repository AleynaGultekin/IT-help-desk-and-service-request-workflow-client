package com.group9.helpdesk.ticket.service;

/** SR-7: tells whether a user has the Technician role (DEF-7, HD-163). */
public interface TechnicianDirectory {

    boolean isTechnician(Long userId);
}
