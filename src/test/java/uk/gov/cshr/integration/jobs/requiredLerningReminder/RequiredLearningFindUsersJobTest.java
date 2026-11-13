package uk.gov.cshr.integration.jobs.requiredLerningReminder;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import uk.gov.cshr.integration.IntegrationTestBase;
import uk.gov.cshr.job.entity.requiredLearningReminders.ProposedReminder;
import uk.gov.cshr.job.repository.requiredLearningReminders.ProposedReminderRepository;
import uk.gov.cshr.service.jobs.JobRunner;
import uk.gov.cshr.service.jobs.requiredLearningReminders.findCourses.RequiredLearningReminderFindCoursesJob;
import uk.gov.cshr.service.jobs.requiredLearningReminders.findUsers.RequiredLearningReminderFindUsersJob;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RequiredLearningFindUsersJobTest extends IntegrationTestBase {

    @Autowired
    private RequiredLearningReminderFindCoursesJob findCoursesJob;

    @Autowired
    private RequiredLearningReminderFindUsersJob findUsersJob;

    @Autowired
    private JobRunner jobRunner;

    @Autowired
    private ProposedReminderRepository repository;

    @Autowired
    private RequiredLearningJobTestData requiredLearningJobTestData;

    @Test
    @Transactional
    public void testRun() {
        requiredLearningJobTestData.generateStubs();
        jobRunner.run(findCoursesJob);
        jobRunner.run(findUsersJob);
        Collection<ProposedReminder> reminders = repository.findAll();
        assertEquals(6, reminders.size());
        for (ProposedReminder reminder : reminders) {
            assertEquals(3, reminder.getReminderOrganisation().getOrganisationId());
        }
    }

}
