package com.group9.helpdesk.ticket.scheduling;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.group9.helpdesk.TestcontainersConfiguration;
import com.group9.helpdesk.ticket.domain.Role;
import com.group9.helpdesk.ticket.domain.Status;
import com.group9.helpdesk.ticket.domain.Ticket;
import com.group9.helpdesk.ticket.domain.TicketHistoryEntry;
import com.group9.helpdesk.ticket.persistence.TicketRepository;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.config.CronTask;
import org.springframework.scheduling.config.ScheduledTaskHolder;
import org.springframework.test.context.TestPropertySource;

/** Nightly auto-close against PostgreSQL in Testcontainers (T10, SR-26). */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@TestPropertySource(locations = "classpath:demo-users-test.properties")
class AutoCloseJobTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-12-17T09:00:00Z"), ZoneOffset.UTC);

    @Autowired
    TicketRepository repository;

    @Autowired
    ApplicationContext context;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void resolvedTicketOlderThanSevenDaysIsClosedAndStoredByTheJob() {
        // Given: a ticket resolved on 17 Dec at 09:00 and saved
        Long id = repository.saveAndFlush(resolvedTicket(CLOCK)).getId();
        Clock jobClock = Clock.offset(CLOCK, Duration.ofDays(7).plusSeconds(1));

        // When: the job runs 7 days and 1 second later
        int closed = new AutoCloseJob(repository, jobClock).closeDueTickets();

        // Then: one ticket is closed, and the database has it as Closed with the system entry
        Ticket loaded = repository.findById(id).orElseThrow();
        assertThat(closed).isEqualTo(1);
        assertThat(loaded.getStatus()).isEqualTo(Status.CLOSED);
        assertThat(loaded.getHistory()).last().isEqualTo(new TicketHistoryEntry(
                jobClock.instant(),
                null,
                "status",
                Status.RESOLVED.name(),
                Status.CLOSED.name(),
                Ticket.AUTO_CLOSE_REASON));
    }

    @Test
    void jobClosesOnlyTheTicketsWhoseWindowIsOver() {
        // Given: resolved on 17 Dec (window over), resolved on 22 Dec (window open), and one In Progress
        Long old = repository.saveAndFlush(resolvedTicket(CLOCK)).getId();
        Long recent = repository.saveAndFlush(resolvedTicket(Clock.offset(CLOCK, Duration.ofDays(5)))).getId();
        Ticket working = Ticket.create("Laptop does not start",
                "The power LED stays off.", "Hardware", "ext. 5678", 1L, CLOCK);
        working.assign(2L, CLOCK);
        working.start(2L);
        Long inProgress = repository.saveAndFlush(working).getId();

        // When: the job runs on 24 Dec at 09:00:01
        int closed = new AutoCloseJob(repository, Clock.offset(CLOCK, Duration.ofDays(7).plusSeconds(1))).closeDueTickets();

        // Then: only the old one is closed
        assertThat(closed).isEqualTo(1);
        assertThat(repository.findById(old).orElseThrow().getStatus()).isEqualTo(Status.CLOSED);
        assertThat(repository.findById(recent).orElseThrow().getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(repository.findById(inProgress).orElseThrow().getStatus()).isEqualTo(Status.IN_PROGRESS);
    }

    @Test
    void jobIsScheduledByTheApplication() {
        // Given / When: the application context has started
        List<String> cronExpressions = context.getBeansOfType(ScheduledTaskHolder.class).values().stream()
                .flatMap(holder -> holder.getScheduledTasks().stream())
                .map(task -> task.getTask())
                .filter(task -> task instanceof CronTask)
                .map(task -> ((CronTask) task).getExpression())
                .toList();

        // Then: a cron task runs every night at 02:00 (public API, no toString() text)
        assertThat(cronExpressions).contains("0 0 2 * * *");
    }

    @Test
    void ticketChangedByAnotherUserIsSkippedAndTheOtherTicketsAreStillClosed() {
        // Given: two tickets resolved on 17 Dec; while the job is loading, the requester
        // reopens the first one through another copy (exactly 7 days later, still allowed)
        Long reopened = repository.saveAndFlush(resolvedTicket(CLOCK)).getId();
        Long other = repository.saveAndFlush(resolvedTicket(CLOCK)).getId();
        TicketRepository reopenWhileLoading =
                reopenAfterLoading(reopened, Clock.offset(CLOCK, Duration.ofDays(7)));
        AutoCloseJob job = new AutoCloseJob(reopenWhileLoading,
                Clock.offset(CLOCK, Duration.ofDays(7).plusSeconds(1)));
        AtomicInteger closed = new AtomicInteger();

        // When: the job runs with its outdated copy of the first ticket (@Version, HD-111)
        assertThatCode(() -> closed.set(job.closeDueTickets())).doesNotThrowAnyException();

        // Then: the outdated ticket is skipped and stays reopened; the other one is closed
        assertThat(closed).hasValue(1);
        assertThat(repository.findById(other).orElseThrow().getStatus()).isEqualTo(Status.CLOSED);
        assertThat(repository.findById(reopened).orElseThrow().getStatus()).isEqualTo(Status.ASSIGNED);
    }

    /** The real repository, but right after findByStatus the requester reopens one ticket. */
    private TicketRepository reopenAfterLoading(Long id, Clock reopenClock) {
        return (TicketRepository) Proxy.newProxyInstance(
                TicketRepository.class.getClassLoader(),
                new Class<?>[] {TicketRepository.class},
                (proxy, method, args) -> {
                    Object result;
                    try {
                        result = method.invoke(repository, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                    if (method.getName().equals("findByStatus")) {
                        Ticket requestersCopy = repository.findById(id).orElseThrow();
                        requestersCopy.reopen(1L, Role.REQUESTER, "Printer is still not working", reopenClock);
                        repository.saveAndFlush(requestersCopy);
                    }
                    return result;
                });
    }

    private static Ticket resolvedTicket(Clock resolvedAt) {
        Ticket ticket = Ticket.create("Printer on floor 2 is broken",
                "It shows error E5 and prints nothing.", "Hardware", "ext. 1234", 1L, CLOCK);
        ticket.assign(2L, CLOCK);
        ticket.start(2L);
        ticket.resolve(2L, "Replaced the toner and cleaned the rollers.", "Hardware", resolvedAt);
        return ticket;
    }
}
