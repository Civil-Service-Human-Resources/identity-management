package uk.gov.cshr.integration.jobs.requiredLerningReminder;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import uk.gov.cshr.domain.jobs.JobType;
import uk.gov.cshr.job.entity.JobExecution;
import uk.gov.cshr.job.entity.requiredLearningReminders.ProposedReminder;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderOrganisation;
import uk.gov.cshr.service.jobs.JobRunner;
import uk.gov.cshr.service.jobs.requiredLearningReminders.RequiredLearningReminderNotificationService;
import uk.gov.cshr.service.jobs.requiredLearningReminders.findUsers.RequiredLearningReminderFindUsersJob;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class RequiredLearningFindUsersJobTest extends RequiredLearningJobsTestBase {

    @Autowired
    private RequiredLearningReminderFindUsersJob findUsersJob;

    @Autowired
    private JobRunner jobRunner;

    @Autowired
    private RequiredLearningReminderNotificationService requiredLearningReminderNotificationService;

    @Test
    @Transactional
    public void testRun() {
        JobExecution findCoursesJob = jobService.createJob(JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_COURSES);
        requiredLearningJobTestData.generateGetCivilServantUidsStub();
        Collection<ReminderOrganisation> reminderOrganisations = requiredLearningJobTestData.generateReminderOrganisations(findCoursesJob);
        reminderOrganisationRepository.saveAll(reminderOrganisations);
        jobRunner.run(findUsersJob);
        Collection<ProposedReminder> reminders = proposedReminderRepository.findAll();
        assertEquals(6, reminders.size());
        for (ProposedReminder reminder : reminders) {
            assertEquals(3, reminder.getReminderOrganisation().getOrganisationId());
        }
    }

    @Test
    @Transactional
    public void testShouldNotStoreUidsThatHaveAlreadyBeenSentAReminder() {
        JobExecution previousJob = jobService.createJob(JobType.REQUIRED_LEARNING_NOTIFICATION_SEND_NOTIFICATIONS);
        requiredLearningReminderNotificationService.createAndStoreNotifications(previousJob, "uid1", List.of("course1"));

        JobExecution findCoursesJob = jobService.createJob(JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_COURSES);
        requiredLearningJobTestData.generateGetCivilServantUidsStub();
        reminderOrganisationRepository.saveAll(requiredLearningJobTestData.generateReminderOrganisations(findCoursesJob));

        jobRunner.run(findUsersJob);
        Collection<ProposedReminder> reminders = proposedReminderRepository.findAll();
        assertEquals(5, reminders.size());
        for (ProposedReminder reminder : reminders) {
            assertEquals(3, reminder.getReminderOrganisation().getOrganisationId());
        }
    }

    @Test
    public void testNoData() {
        assertDoesNotThrow(() -> jobRunner.run(findUsersJob));
        // This job is set to delete the jobExecution if there isn't any data processed
        assertEquals(0, jobExecutionRepository.findAll().size());
    }

}
