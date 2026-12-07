package uk.gov.cshr.service.jobs.requiredLearningReminders.findCourses;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uk.gov.cshr.domain.jobs.JobResult;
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

    public JobResult run(JobExecution jobExecution) {
        boolean actionTaken = config.getDaysToRemind().stream().anyMatch(daysToDeadline -> {
            log.info("Getting mandated learning due in {}", daysToDeadline);
            return !organisationReminderService.fetchAndStoreOrganisationReminderActions(jobExecution, daysToDeadline).isEmpty();
        });
        return new JobResult(actionTaken);
    }
}
