package uk.gov.cshr.integration.jobs.requiredLerningReminder;

import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import uk.gov.cshr.integration.IntegrationTestBase;
import uk.gov.cshr.job.repository.JobExecutionRepository;
import uk.gov.cshr.job.repository.requiredLearningReminders.ProposedReminderRepository;
import uk.gov.cshr.job.repository.requiredLearningReminders.ReminderOrganisationRepository;
import uk.gov.cshr.job.repository.requiredLearningReminders.RequiredLearningReminderNotificationRepository;
import uk.gov.cshr.service.jobs.JobService;

public class RequiredLearningJobsTestBase extends IntegrationTestBase {

    @Autowired
    protected ProposedReminderRepository proposedReminderRepository;
    @Autowired
    protected ReminderOrganisationRepository reminderOrganisationRepository;
    @Autowired
    protected RequiredLearningReminderNotificationRepository requiredLearningReminderNotificationRepository;
    @Autowired
    protected JobExecutionRepository jobExecutionRepository;

    @Autowired
    protected RequiredLearningJobTestData requiredLearningJobTestData;
    @Autowired
    protected JobService jobService;

    @AfterEach
    public void after() {
        proposedReminderRepository.deleteAll();
        reminderOrganisationRepository.deleteAll();
        requiredLearningReminderNotificationRepository.deleteAll();
        jobExecutionRepository.deleteAll();
    }

}
