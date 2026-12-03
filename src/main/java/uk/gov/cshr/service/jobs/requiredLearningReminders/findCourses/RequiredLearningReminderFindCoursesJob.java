package uk.gov.cshr.service.jobs.requiredLearningReminders.findCourses;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uk.gov.cshr.domain.jobs.JobType;
import uk.gov.cshr.job.entity.JobExecution;
import uk.gov.cshr.service.jobs.ConfiguredJob;
import uk.gov.cshr.service.jobs.requiredLearningReminders.OrganisationReminderService;

@Service
@Slf4j
public class RequiredLearningReminderFindCoursesJob extends ConfiguredJob<RequiredLearningReminderProducerFindCoursesConfiguration> {

    private final OrganisationReminderService organisationReminderService;

    public RequiredLearningReminderFindCoursesJob(RequiredLearningReminderProducerFindCoursesConfiguration config, OrganisationReminderService organisationReminderService) {
        super(config);
        this.organisationReminderService = organisationReminderService;
    }

    @Override
    public JobType getJobType() {
        return JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_COURSES;
    }

    public void run(JobExecution jobExecution) {
        config.getDaysToRemind().forEach(daysToDeadline -> {
            log.info("Getting mandated learning due in {}", daysToDeadline);
            organisationReminderService.fetchAndStoreOrganisationReminderActions(jobExecution, daysToDeadline);
        });
    }
}
