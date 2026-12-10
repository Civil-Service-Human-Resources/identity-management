package uk.gov.cshr.service.jobs.requiredLearningReminders.findUsers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.cshr.domain.jobs.JobResult;
import uk.gov.cshr.domain.jobs.JobType;
import uk.gov.cshr.job.entity.JobExecution;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderOrganisation;
import uk.gov.cshr.job.entity.requiredLearningReminders.RequiredLearningReminderNotification;
import uk.gov.cshr.service.csrs.CsrsService;
import uk.gov.cshr.service.jobs.requiredLearningReminders.OrganisationReminderService;
import uk.gov.cshr.service.jobs.requiredLearningReminders.RequiredLearningReminderNotificationService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequiredLearningReminderFindUsersJobTest {

    @Mock
    private RequiredLearningReminderFindUsersJobConfiguration config;

    @Mock
    private OrganisationReminderService organisationReminderService;

    @Mock
    private RequiredLearningReminderNotificationService requiredLearningReminderNotificationService;

    @Mock
    private CsrsService csrsService;

    @Mock
    private JobExecution jobExecution;

    @InjectMocks
    private RequiredLearningReminderFindUsersJob job;

    private final Integer orgId = 1;

    @Test
    void testGetJobType() {
        assertEquals(JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_USERS, job.getJobType());
    }

    private ReminderOrganisation getReminderOrganisation(List<String> courseIds) {
        ReminderOrganisation reminderOrganisation = mock(ReminderOrganisation.class);
        when(reminderOrganisation.getOrganisationId()).thenReturn(orgId);
        when(reminderOrganisation.getCourseIds()).thenReturn(courseIds);
        return reminderOrganisation;
    }

    @Test
    void testRun_NoOrganisationToProcess() {
        when(organisationReminderService.fetchUnprocessedRemindersForOrganisation()).thenReturn(null);

        JobResult result = job.run(jobExecution);

        assertNotNull(result);
        assertFalse(result.actionTaken());

        verify(organisationReminderService).fetchUnprocessedRemindersForOrganisation();
        verifyNoMoreInteractions(csrsService, requiredLearningReminderNotificationService);
    }

    @Test
    void testRun_OrganisationFound_NoRemindersSentYet() {
        List<String> courseIds = List.of("course-1", "course-2");
        ReminderOrganisation reminderOrganisation = getReminderOrganisation(courseIds);
        when(organisationReminderService.fetchUnprocessedRemindersForOrganisation()).thenReturn(reminderOrganisation);

        List<String> uids = new ArrayList<>(Arrays.asList("user-1", "user-2", "user-3"));
        when(csrsService.getCivilServantUidsForOrganisation(orgId)).thenReturn(uids);

        when(requiredLearningReminderNotificationService.getSentRemindersForOrganisationToday(uids, courseIds))
                .thenReturn(Collections.emptyList());

        JobResult result = job.run(jobExecution);

        assertNotNull(result);
        assertTrue(result.actionTaken());

        verify(organisationReminderService).storeUidsForOrganisation(
                eq(jobExecution),
                eq(reminderOrganisation),
                argThat(list -> list.size() == 3 && list.containsAll(Arrays.asList("user-1", "user-2", "user-3")))
        );
    }

    @Test
    void testRun_OrganisationFound_SomeRemindersAlreadySent() {
        List<String> courseIds = List.of("course-1");
        ReminderOrganisation reminderOrganisation = getReminderOrganisation(courseIds);
        when(organisationReminderService.fetchUnprocessedRemindersForOrganisation()).thenReturn(reminderOrganisation);

        List<String> uids = new ArrayList<>(Arrays.asList("user-1", "user-2", "user-3"));
        when(csrsService.getCivilServantUidsForOrganisation(orgId)).thenReturn(uids);

        RequiredLearningReminderNotification notification = mock(RequiredLearningReminderNotification.class);
        when(notification.getUserId()).thenReturn("user-2");

        when(requiredLearningReminderNotificationService.getSentRemindersForOrganisationToday(uids, courseIds))
                .thenReturn(Collections.singletonList(notification));

        JobResult result = job.run(jobExecution);

        assertNotNull(result);
        assertTrue(result.actionTaken());

        verify(organisationReminderService).storeUidsForOrganisation(
                eq(jobExecution),
                eq(reminderOrganisation),
                argThat(list -> list.size() == 2 && list.contains("user-1") && list.contains("user-3") && !list.contains("user-2"))
        );
    }
}
