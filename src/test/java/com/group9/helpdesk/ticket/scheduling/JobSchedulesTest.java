package com.group9.helpdesk.ticket.scheduling;

import static org.assertj.core.api.Assertions.assertThat;

import com.group9.helpdesk.TestcontainersConfiguration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.config.CronTask;
import org.springframework.scheduling.config.ScheduledTaskHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;

/**
 * Both jobs are scheduled by the application (HD-119, HD-149). The test suite switches the schedulers off
 * (src/test/resources/config/application.properties, review #117); this class switches them on with the
 * production expressions and closes its context afterwards, so a real scheduler never runs next to other tests.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@TestPropertySource(locations = "classpath:demo-users-test.properties", properties = {
        "helpdesk.auto-close.cron=0 0 2 * * *",
        "helpdesk.escalation.cron=0 */5 * * * *"
})
@DirtiesContext
class JobSchedulesTest {

    @Autowired
    ApplicationContext context;

    @Test
    void autoCloseJobIsScheduledEveryNightAt2() {
        assertThat(cronOf("AutoCloseJob.")).containsExactly("0 0 2 * * *");
    }

    @Test
    void escalationJobIsScheduledEvery5Minutes() {
        assertThat(cronOf("EscalationJob.escalateDueTickets")).containsExactly("0 */5 * * * *");
    }

    private List<String> cronOf(String job) {
        return context.getBeansOfType(ScheduledTaskHolder.class).values().stream()
                .flatMap(holder -> holder.getScheduledTasks().stream())
                .map(scheduled -> scheduled.getTask())
                .filter(CronTask.class::isInstance)
                .map(CronTask.class::cast)
                .filter(task -> task.getRunnable().toString().contains(job))
                .map(CronTask::getExpression)
                .toList();
    }
}
