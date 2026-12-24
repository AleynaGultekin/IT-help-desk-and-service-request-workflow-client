package com.group9.helpdesk.ticket.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Entity
@Table(name = "ticket")
public class Ticket {

    private static final int MIN_RESOLUTION_NOTE_LENGTH = 20;
    private static final ReopenPolicy REOPEN_POLICY = new ReopenPolicy();
    public static final String AUTO_CLOSE_REASON =
            "Closed automatically: no action within 7 days after resolution.";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Optimistic locking: a save based on an outdated copy is rejected (SR-20, HD-111). */
    @Version
    private long version;

    private String title;
    private String description;
    private String category;
    private String contactInfo;
    private Long requesterId;

    @Enumerated(EnumType.STRING)
    private Status status;
    @Enumerated(EnumType.STRING)
    private Priority priority;
    private Long assigneeId;
    private String resolutionNote;
    private String resolutionCategory;
    private int reopenCount;
    private Instant createdAt;
    private Instant firstRespondedAt;
    private Instant resolvedAt;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ticket_history", joinColumns = @JoinColumn(name = "ticket_id"))
    @OrderColumn(name = "entry_index")
    private List<TicketHistoryEntry> history = new ArrayList<>();

    /** For JPA only. */
    protected Ticket() {
    }

    public Ticket(String title, String description, String category,
                  String contactInfo, Long requesterId) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.contactInfo = contactInfo;
        this.requesterId = requesterId;
        this.status = Status.NEW;
    }

    public static Ticket create(String title, String description, String category,
                                String contactInfo, Long requesterId, Clock clock) {
        Ticket ticket = new Ticket(title, description, category, contactInfo, requesterId);
        ticket.createdAt = clock.instant();
        return ticket;
    }

    /** Without a user: records changedBy = null for a reassignment from On Hold. Not for HTTP requests – TicketService uses the overload with the manager id (HD-167). */
    public void assign(Long technicianId, Clock clock) {
        assign(technicianId, null, clock);
    }

    /** DEF-9 (HD-167): the manager who assigns becomes changedBy of the On Hold reassignment entry. */
    public void assign(Long technicianId, Long managerId, Clock clock) {
        requireStatusIn(EnumSet.of(Status.NEW, Status.ASSIGNED, Status.IN_PROGRESS, Status.ON_HOLD),
                "A ticket can only be assigned while New, Assigned, In Progress or On Hold.");
        if (technicianId == null) {
            throw new InvalidTicketInputException("Technician ID cannot be null");
        }
        if (this.status == Status.ON_HOLD) {
            changeStatus(Status.ASSIGNED, managerId, "Reassigned while On Hold", clock.instant());
        }
        this.assigneeId = technicianId;
        this.status = Status.ASSIGNED;
        if (this.firstRespondedAt == null) {
            this.firstRespondedAt = clock.instant();
        }
    }

    public void start(Long technicianId) {
        requireAssignee(technicianId, "Only the assigned technician can start this ticket.");
        requireStatus(Status.ASSIGNED, "Ticket must be assigned before starting");
        this.status = Status.IN_PROGRESS;
    }

    public void resolve(Long technicianId, String note, String resolutionCategory, Clock clock) {
        requireAssignee(technicianId, "Only the assigned technician can resolve this ticket.");
        requireStatus(Status.IN_PROGRESS, "Ticket must be in progress before resolving");
        if (note == null || note.strip().length() < MIN_RESOLUTION_NOTE_LENGTH) {
            throw new InvalidTicketInputException(
                    "Resolution note must be at least " + MIN_RESOLUTION_NOTE_LENGTH + " characters."
            );
        }
        if (resolutionCategory == null || resolutionCategory.isBlank()) {
            throw new InvalidTicketInputException("Resolution category is required.");
        }
        this.resolutionNote = note.strip();
        this.resolutionCategory = resolutionCategory;
        this.resolvedAt = clock.instant();
        changeStatus(Status.RESOLVED, technicianId, null, resolvedAt);
    }

    /** SR-11, SR-14: a deadline has passed and its obligation was not fulfilled in time. */
    public boolean isOverdue(Clock clock) {
        DeadlineCalculator calculator = new DeadlineCalculator(clock);
        return calculator.isResponseOverdue(effectivePriority(), createdAt, firstRespondedAt)
                || (status != Status.RESOLVED && status != Status.CLOSED
                && clock.instant().isAfter(resolutionDeadline(calculator)));
    }

    /** Sets the new status and records the change in the history (SR-13, HD-102). */
    private void changeStatus(Status target, Long userId, String reason, Instant at) {
        Status previous = this.status;
        this.status = target;
        record("status", previous.name(), target.name(), userId, reason, at);
    }

    /** One history entry for a changed field (SR-6, SR-13); also used by escalation later (D16). */
    private void record(String field, String oldValue, String newValue, Long userId, String reason, Instant at) {
        history.add(new TicketHistoryEntry(at, userId, field, oldValue, newValue, reason));
    }

    public void changePriority(Priority newPriority, Long userId, Role role, Clock clock) {
        if (role != Role.MANAGER) {
            throw new TransitionNotPermittedException("Only managers can change ticket priority");
        }
        if (newPriority == null) {
            throw new InvalidTicketInputException("Priority is required");
        }
        if (status == Status.CLOSED || status == Status.CANCELLED) {
            throw new InvalidTicketStateException("Priority cannot be changed for closed or cancelled tickets");
        }
        Priority previous = this.priority;
        this.priority = newPriority;
        record("priority", previous == null ? null : previous.name(), newPriority.name(), userId, null, clock.instant());
    }

    public void reopen(Long userId, Role role, String reason, Clock clock) {
        boolean isOwner = requesterId != null && requesterId.equals(userId);
        if (role != Role.MANAGER && !isOwner) {
            throw new TransitionNotPermittedException(
                    "Only the requester who owns the ticket or a manager can reopen it.");
        }
        requireStatus(Status.RESOLVED, "Only a resolved ticket can be reopened");
        if (reason == null || reason.isBlank()) {
            throw new InvalidTicketInputException("A reopen reason is required.");
        }
        if (!REOPEN_POLICY.canReopen(reopenCount)) {
            throw new InvalidTicketStateException(
                    "This ticket has already been reopened " + ReopenPolicy.MAX_REOPENS + " times.");
        }
        if (!REOPEN_POLICY.isWithinReopenWindow(resolvedAt, clock.instant())) {
            throw new InvalidTicketStateException(
                    "A ticket can only be reopened within 7 days after it was resolved.");
        }
        Instant now = clock.instant();
        DeadlineCalculator calculator = new DeadlineCalculator(clock);
        Instant start = resolutionStart();
        String oldDeadline = start == null ? null : calculator.resolutionDeadline(effectivePriority(), start).toString();
        record("resolutionDeadline", oldDeadline,
                calculator.resolutionDeadline(effectivePriority(), now).toString(), userId, null, now);
        changeStatus(Status.ASSIGNED, userId, reason, now);
        this.reopenCount++;
    }

    /** CR-1, SR-21 – SR-24: records a missed deadline as an escalation entry in the history (D16). */
    public void checkEscalation(Clock clock) {
        EscalationPolicy policy = new EscalationPolicy(new DeadlineCalculator(clock));
        if (policy.shouldEscalateForFirstResponse(priority, status, createdAt, firstRespondedAt)) {
            escalateOnce("FIRST_RESPONSE", clock.instant());
        }
        if (policy.shouldEscalateForResolution(priority, status,
                resolutionStart().plus(timeOnHold(clock.instant())))) {
            escalateOnce("RESOLUTION", clock.instant());
        }
    }

    /** A8: at most one escalation entry per deadline type, also after a removal (D16). */
    private void escalateOnce(String deadlineType, Instant at) {
        boolean renewedByReopen = "RESOLUTION".equals(deadlineType);
        for (int i = history.size() - 1; i >= 0; i--) {
            TicketHistoryEntry entry = history.get(i);
            if (renewedByReopen && isReopen(entry)) {
                break;
            }
            if ("escalation".equals(entry.fieldName()) && deadlineType.equals(entry.newValue())) {
                return;
            }
        }
        record("escalation", null, deadlineType, null, priority.name(), at);
    }

    /** SR-24: the manager removes the escalation flag with a reason (D16). */
    public void removeEscalation(Long userId, Role role, String reason, Clock clock) {
        if (role != Role.MANAGER) {
            throw new TransitionNotPermittedException("Only managers can remove escalation");
        }
        for (String type : activeEscalations()) {
            record("escalation", type, "REMOVED", userId, reason, clock.instant());
        }
    }

    /** HD-152 (SR-23): the latest escalation entry that is not a removal. */
    public Optional<TicketHistoryEntry> latestEscalation() {
        for (int i = history.size() - 1; i >= 0; i--) {
            TicketHistoryEntry entry = history.get(i);
            if ("escalation".equals(entry.fieldName()) && !"REMOVED".equals(entry.newValue())) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    /** SR-24: escalated until the flag is removed or the ticket is resolved. */
    public boolean isEscalated() {
        if (status == Status.RESOLVED || status == Status.CLOSED || status == Status.CANCELLED) {
            return false;
        }
        return !activeEscalations().isEmpty();
    }

    /** Deadline types escalated and not removed yet, read from the history (D16). */
    private Set<String> activeEscalations() {
        Set<String> active = new HashSet<>();
        for (TicketHistoryEntry entry : history) {
            if (isReopen(entry)) {
                active.clear();
                continue;
            }
            if (!"escalation".equals(entry.fieldName())) {
                continue;
            }
            if ("REMOVED".equals(entry.newValue())) {
                active.remove(entry.oldValue());
            } else {
                active.add(entry.newValue());
            }
        }
        return active;
    }

    /** T5, SR-19: the assigned technician puts an In Progress ticket On Hold. */
    public void hold(Long technicianId, String reason, Clock clock) {
        requireAssignee(technicianId, "Only the assigned technician can put this ticket on hold.");
        requireStatus(Status.IN_PROGRESS, "Only an In Progress ticket can be put on hold");
        changeStatus(Status.ON_HOLD, technicianId, reason, clock.instant());
    }

    /** T6, SR-19: the assigned technician resumes work on an On Hold ticket. */
    public void resume(Long technicianId, Clock clock) {
        requireAssignee(technicianId, "Only the assigned technician can resume this ticket.");
        requireStatus(Status.ON_HOLD, "Only an On Hold ticket can be resumed");
        changeStatus(Status.IN_PROGRESS, technicianId, null, clock.instant());
    }

    /** T10, SR-26: the system closes a Resolved ticket when the reopen window (SR-10) is over. */
    public boolean autoCloseIfDue(Clock clock) {
        Instant now = clock.instant();
        if (status != Status.RESOLVED || REOPEN_POLICY.isWithinReopenWindow(resolvedAt, now)) {
            return false;
        }
        changeStatus(Status.CLOSED, null, AUTO_CLOSE_REASON, now);
        return true;
    }

    /** SR-15, SR-25: the resolution deadline of this ticket; SR-14: Medium while no priority is set. */
    public Instant resolutionDeadline(DeadlineCalculator calculator) {
        return calculator.resolutionDeadline(effectivePriority(), resolutionStart())
                .plus(timeOnHold(calculator.now()));
    }

    /** CR-2: time On Hold since the deadline start, from the status history (no extra fields). */
    private Duration timeOnHold(Instant now) {
        Duration total = Duration.ZERO;
        Instant heldAt = null;
        Instant start = resolutionStart();
        for (TicketHistoryEntry entry : history) {
            if (!"status".equals(entry.fieldName()) || entry.changedAt().isBefore(start)) {
                continue;
            }
            if (Status.ON_HOLD.name().equals(entry.newValue())) {
                heldAt = entry.changedAt();
            } else if (heldAt != null && Status.ON_HOLD.name().equals(entry.oldValue())) {
                total = total.plus(Duration.between(heldAt, entry.changedAt()));
                heldAt = null;
            }
        }
        if (heldAt != null) {
            total = total.plus(Duration.between(heldAt, now));
        }
        return total;
    }

    /** SR-25: the resolution deadline starts at the latest reopen (from the history), otherwise at creation. */
    private Instant resolutionStart() {
        for (int i = history.size() - 1; i >= 0; i--) {
            TicketHistoryEntry entry = history.get(i);
            if (isReopen(entry)) {
                return entry.changedAt();
            }
        }
        return createdAt;
    }

    /** SR-14: a ticket without a priority is handled as Medium. */
    public Priority effectivePriority() {
        return priority == null ? Priority.MEDIUM : priority;
    }

    /** SR-25: a status change from Resolved back to Assigned is a reopen. */
    private static boolean isReopen(TicketHistoryEntry entry) {
        return "status".equals(entry.fieldName())
                && Status.RESOLVED.name().equals(entry.oldValue())
                && Status.ASSIGNED.name().equals(entry.newValue());
    }

    /** SR-19: only the technician assigned to the ticket. */
    private void requireAssignee(Long technicianId, String message) {
        if (!Objects.equals(technicianId, this.assigneeId)) {
            throw new TransitionNotPermittedException(message);
        }
    }

    private void requireStatus(Status expected, String message) {
        requireStatusIn(EnumSet.of(expected), message);
    }

    public Long getId() {
        return id;
    }

    public long getVersion() {
        return version;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public Long getRequesterId() {
        return requesterId;
    }

    public Status getStatus() {
        return status;
    }

    public Priority getPriority() {
        return priority;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public String getResolutionCategory() {
        return resolutionCategory;
    }

    public int getReopenCount() {
        return reopenCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getFirstRespondedAt() {
        return firstRespondedAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public List<TicketHistoryEntry> getHistory() {
        return List.copyOf(history);
    }

    private void requireStatusIn(Set<Status> allowed, String message) {
        if (!allowed.contains(this.status)) {
            throw new InvalidTicketStateException(message);
        }
    }
}
