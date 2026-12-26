package com.group9.helpdesk.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.group9.helpdesk.ticket.domain.TicketHistoryEntry;
import com.group9.helpdesk.ticket.scheduling.EscalationJob;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Acceptance scenario 3 – deadline missed, escalation, concurrent assignment (docs/specifications.md, AC3.1 – AC3.6;
 * AC3.3 since HD-152). Real HTTP, times in UTC, Mon 14 Dec 2026. Instead of waiting for the 5-minute
 * schedule, the test calls EscalationJob directly (HD-149), like Scenario 1 calls AutoCloseJob.
 */
class Scenario3AcceptanceTest extends AcceptanceTestBase {

    @Autowired
    EscalationJob escalationJob;

    @Test
    void missedFirstResponseIsEscalatedAndOnlyOneOfTwoConcurrentAssignmentsIsSaved() {
        // Initial state: a High ticket created at 09:00, nobody assigns it – first response due at 13:00 (SR-15)
        long id = highTicketCreatedAt9();

        // AC3.1 – 13:00:00: neither overdue nor escalated (SR-11, SR-21, E9)
        at("2026-12-14T13:00:00Z");
        escalationJob.escalateDueTickets();
        assertThat(idsIn("$.overdue")).doesNotContain(id);
        assertThat(idsIn("$.escalated")).doesNotContain(id);

        // AC3.2 – 13:00:01: overdue and escalated, status still New, one escalation entry (SR-22, D16)
        at("2026-12-14T13:00:01Z");
        assertThat(escalationJob.escalateDueTickets()).isEqualTo(1);
        assertThat(idsIn("$.overdue")).contains(id);
        assertThat(idsIn("$.escalated")).contains(id);
        assertThat((String) json(get(MANAGER, "/api/tickets/" + id), "$.status")).isEqualTo("NEW");
        assertThat(escalationEntries(id)).singleElement().satisfies(entry -> {
            assertThat(entry.newValue()).isEqualTo("FIRST_RESPONSE");
            assertThat(entry.reason()).isEqualTo("HIGH");
            assertThat(entry.changedAt()).isEqualTo(Instant.parse("2026-12-14T13:00:01Z"));
        });


        // AC3.3 – the manager's dashboard shows the reason and the time of the escalation (SR-23, HD-152)
        ResponseEntity<String> dashboard = get(MANAGER, "/api/dashboard");
        assertThat(((Number) json(dashboard, "$.escalated[0].id")).longValue()).isEqualTo(id);
        assertThat((String) json(dashboard, "$.escalated[0].escalationReason")).isEqualTo("FIRST_RESPONSE");
        assertThat((String) json(dashboard, "$.escalated[0].escalatedAt")).isEqualTo("2026-12-14T13:00:01Z");

        // AC3.4 – 13:30: Deniz and Ece read the same version; Deniz assigns Mert (2) first, Ece's Selin (4) gets 409
        at("2026-12-14T13:30:00Z");
        long seenByBoth = versionIn(get(MANAGER, "/api/tickets/" + id));
        ResponseEntity<String> deniz = post(MANAGER, "/api/tickets/" + id + "/assign",
                "{\"technicianId\": 2, \"version\": " + seenByBoth + "}");
        ResponseEntity<String> ece = post(MANAGER, "/api/tickets/" + id + "/assign",
                "{\"technicianId\": 4, \"version\": " + seenByBoth + "}");
        assertThat(deniz.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(ece.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(repository.findById(id).orElseThrow().getAssigneeId()).isEqualTo(2L);
        assertThat((String) json(get(MANAGER, "/api/tickets/" + id), "$.status")).isEqualTo("ASSIGNED");

        // AC3.5 – the escalation stays after the late assignment; a later run adds no second entry (SR-24, A8)
        at("2026-12-14T13:35:00Z");
        escalationJob.escalateDueTickets();
        assertThat(idsIn("$.escalated")).contains(id);
        assertThat(escalationEntries(id)).hasSize(1);
        // Final state: the first response stays recorded as late (13:30 > 13:00)
        assertThat(repository.findById(id).orElseThrow().getFirstRespondedAt())
                .isEqualTo(Instant.parse("2026-12-14T13:30:00Z"));
    }

    @Test
    void onHoldHighTicketIsNotEscalatedAndAfterTheResumeOnlyTheRemainingTimeCounts() {
        // A High ticket created at 09:00, assigned at 09:30 (first response in time), started at 10:00, On Hold at 11:00
        long id = highTicketCreatedAt9();
        at("2026-12-14T09:30:00Z");
        assertThat(post(MANAGER, "/api/tickets/" + id + "/assign", "{\"technicianId\": 2, \"version\": " + versionOf(id) + "}").getStatusCode()).isEqualTo(HttpStatus.OK);
        at("2026-12-14T10:00:00Z");
        assertThat(post(TECHNICIAN, "/api/tickets/" + id + "/start", "{\"version\": " + versionOf(id) + "}").getStatusCode()).isEqualTo(HttpStatus.OK);
        at("2026-12-14T11:00:00Z");
        ResponseEntity<String> held = post(TECHNICIAN, "/api/tickets/" + id + "/hold",
                "{\"reason\": \"Waiting for a spare part\", \"version\": " + versionOf(id) + "}");
        assertThat((String) json(held, "$.status")).isEqualTo("ON_HOLD");

        // AC3.6 – Tue 09:00:01, after the original resolution deadline: not escalated while On Hold (E8)
        at("2026-12-15T09:00:01Z");
        assertThat(escalationJob.escalateDueTickets()).isZero();
        assertThat(idsIn("$.escalated")).doesNotContain(id);

        // CR-2 – resumed Tue 10:00 after 23 h On Hold, so the resolution deadline moves to Wed 08:00
        at("2026-12-15T10:00:00Z");
        assertThat(post(TECHNICIAN, "/api/tickets/" + id + "/resume", "{\"version\": " + versionOf(id) + "}").getStatusCode()).isEqualTo(HttpStatus.OK);
        at("2026-12-16T08:00:00Z");
        assertThat(escalationJob.escalateDueTickets()).isZero();
        at("2026-12-16T08:00:01Z");
        assertThat(escalationJob.escalateDueTickets()).isEqualTo(1);
        assertThat(escalationEntries(id)).singleElement()
                .satisfies(entry -> assertThat(entry.newValue()).isEqualTo("RESOLUTION"));
    }

    private long highTicketCreatedAt9() {
        at("2026-12-14T09:00:00Z");
        ResponseEntity<String> created = post(REQUESTER, "/api/tickets", """
                {"title": "Projector in B-204 does not turn on", "description": "It does not turn on.",
                 "category": "Hardware", "contactInfo": "ext. 2204"}
                """);
        long id = ((Number) json(created, "$.id")).longValue();
        assertThat(post(MANAGER, "/api/tickets/" + id + "/priority",
                "{\"priority\": \"HIGH\", \"version\": " + versionIn(created) + "}").getStatusCode())
                .isEqualTo(HttpStatus.OK);
        return id;
    }

    private List<Long> idsIn(String list) {
        List<Number> ids = json(get(MANAGER, "/api/dashboard"), list + "[*].id");
        return ids.stream().map(Number::longValue).toList();
    }

    private List<TicketHistoryEntry> escalationEntries(long id) {
        return repository.findById(id).orElseThrow().getHistory().stream()
                .filter(entry -> "escalation".equals(entry.fieldName()))
                .toList();
    }

    private static long versionIn(ResponseEntity<String> answer) {
        return ((Number) json(answer, "$.version")).longValue();
    }
}
