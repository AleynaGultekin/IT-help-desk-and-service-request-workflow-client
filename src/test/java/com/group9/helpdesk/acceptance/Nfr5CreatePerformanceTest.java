package com.group9.helpdesk.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.group9.helpdesk.ticket.domain.Ticket;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * NFR-5 (HD-147): the system creates a ticket within 1 s for at least 95 of 100 consecutive requests,
 * with 1,000 existing tickets in Testcontainers PostgreSQL. Real HTTP, HTTP Basic (bcrypt) included.
 */
class Nfr5CreatePerformanceTest extends AcceptanceTestBase {

    private static final int EXISTING_TICKETS = 1_000;
    private static final int REQUESTS = 100;
    private static final long LIMIT_MS = 1_000;

    @Test
    void atLeast95Of100ConsecutiveCreatesFinishWithinOneSecond() {
        // Given: 1,000 existing tickets
        List<Ticket> existing = new ArrayList<>();
        for (int i = 1; i <= EXISTING_TICKETS; i++) {
            existing.add(Ticket.create("Existing ticket " + i, "Seed for NFR-5.", "Hardware", "ext. 2204", 1L, clock));
        }
        repository.saveAll(existing);
        assertThat(repository.count()).isEqualTo(EXISTING_TICKETS);

        // When: the requester creates 100 tickets one after another over real HTTP
        List<Long> millis = new ArrayList<>();
        for (int i = 1; i <= REQUESTS; i++) {
            long start = System.nanoTime();
            ResponseEntity<String> response = post(REQUESTER, "/api/tickets", """
                    {"title": "NFR-5 ticket %d", "description": "Measured create.", "category": "Hardware", "contactInfo": "ext. 2204"}
                    """.formatted(i));
            millis.add((System.nanoTime() - start) / 1_000_000);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        }

        // Context, not part of NFR-5: login only - 100 consecutive GET /actuator/info with the same demo user (bcrypt)
        List<Long> loginMillis = new ArrayList<>();
        for (int i = 1; i <= REQUESTS; i++) {
            long start = System.nanoTime();
            assertThat(get(REQUESTER, "/actuator/info").getStatusCode()).isEqualTo(HttpStatus.OK);
            loginMillis.add((System.nanoTime() - start) / 1_000_000);
        }
        List<Long> loginSorted = loginMillis.stream().sorted().toList();
        System.out.printf("NFR-5 context: login only (GET /actuator/info) median %d, p95 %d ms%n",
                loginSorted.get(REQUESTS / 2), loginSorted.get(94));

        // Then: at least 95 of them within 1 s; the numbers are printed for docs/nfr/NFR-5.md
        List<Long> sorted = millis.stream().sorted().toList();
        long within = millis.stream().filter(ms -> ms <= LIMIT_MS).count();
        System.out.printf("NFR-5: %d of %d within %d ms; min %d, median %d, p95 %d, max %d ms; first request %d ms%n",
                within, REQUESTS, LIMIT_MS, sorted.get(0), sorted.get(REQUESTS / 2), sorted.get(94),
                sorted.get(REQUESTS - 1), millis.get(0));
        assertThat(within).isGreaterThanOrEqualTo(95);
    }
}
