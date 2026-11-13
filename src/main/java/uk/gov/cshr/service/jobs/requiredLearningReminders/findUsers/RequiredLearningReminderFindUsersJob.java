package uk.gov.cshr.service.jobs.requiredLearningReminders.findUsers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uk.gov.cshr.domain.jobs.JobType;
import uk.gov.cshr.job.entity.JobExecution;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderOrganisation;
import uk.gov.cshr.service.csrs.CsrsService;
import uk.gov.cshr.service.jobs.ConfiguredJob;
import uk.gov.cshr.service.jobs.requiredLearningReminders.OrganisationReminderService;

import java.util.Collection;

@Service
@Slf4j
public class RequiredLearningReminderFindUsersJob extends ConfiguredJob<RequiredLearningReminderFindUsersJobConfiguration> {

    private final OrganisationReminderService organisationReminderService;
    private final CsrsService csrsService;

    public RequiredLearningReminderFindUsersJob(RequiredLearningReminderFindUsersJobConfiguration config, OrganisationReminderService organisationReminderService, CsrsService csrsService) {
        super(config);
        this.organisationReminderService = organisationReminderService;
        this.csrsService = csrsService;
    }

    @Override
    public JobType getJobType() {
        return JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_USERS;
    }

    public void run(JobExecution jobExecution) {
        ReminderOrganisation reminderOrganisation = organisationReminderService.fetchUnprocessedRemindersForOrganisation();
        if (reminderOrganisation == null) {
            log.info("No organisations to process. Skipping.");
            return;
        }
        log.info("Found organisation {}", reminderOrganisation.getOrganisationId());
        Collection<String> uids = csrsService.getCivilServantUidsForOrganisation(reminderOrganisation.getOrganisationId());
        organisationReminderService.storeUidsForOrganisation(jobExecution, reminderOrganisation, uids);
    }
}
