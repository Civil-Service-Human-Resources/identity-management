package uk.gov.cshr.service.jobs.requiredLearningReminders.sendReminders;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uk.gov.cshr.client.cslService.models.LearnerRecordEvent;
import uk.gov.cshr.domain.jobs.JobType;
import uk.gov.cshr.domain.jobs.requiredLearningReminders.ProposedNotificationMap;
import uk.gov.cshr.job.entity.JobExecution;
import uk.gov.cshr.job.entity.requiredLearningReminders.RequiredLearningReminderNotification;
import uk.gov.cshr.service.cslService.CslService;
import uk.gov.cshr.service.jobs.ConfiguredJob;
import uk.gov.cshr.service.jobs.requiredLearningReminders.OrganisationReminderService;
import uk.gov.cshr.service.jobs.requiredLearningReminders.RequiredLearningReminderNotificationService;
import uk.gov.cshr.service.security.IdentityService;

import java.util.Collection;
import java.util.Map;

@Service
@Slf4j
public class RequiredLearningReminderSendRemindersJob extends ConfiguredJob<RequiredLearningReminderSendRemindersJobConfiguration> {

    private final OrganisationReminderService organisationReminderService;
    private final CslService cslService;
    private final RequiredLearningReminderNotificationService requiredLearningReminderNotificationService;
    private final IdentityService identityService;

    public RequiredLearningReminderSendRemindersJob(RequiredLearningReminderSendRemindersJobConfiguration config, OrganisationReminderService organisationReminderService, CslService cslService, RequiredLearningReminderNotificationService requiredLearningReminderNotificationService, IdentityService identityService) {
        super(config);
        this.organisationReminderService = organisationReminderService;
        this.cslService = cslService;
        this.requiredLearningReminderNotificationService = requiredLearningReminderNotificationService;
        this.identityService = identityService;
    }

    @Override
    public JobType getJobType() {
        return JobType.REQUIRED_LEARNING_NOTIFICATION_SEND_NOTIFICATIONS;
    }

    public void run(JobExecution jobExecution) {
        ProposedNotificationMap proposedNotifications = organisationReminderService.fetchReminderOrganisationForUnprocessedUsers();
        log.info("Filtering users out that have already been sent a reminder today");
        Collection<RequiredLearningReminderNotification> sentRemindersByUserId = requiredLearningReminderNotificationService.getSentRemindersByUserIdForToday(proposedNotifications.keySet(), proposedNotifications.getCourses().keySet());
        proposedNotifications.filterOutReminders(sentRemindersByUserId);
        log.info("Filtering user list down to first {} users", config.getUsersToProcess());
        proposedNotifications = proposedNotifications.filterByUserCount(config.getUsersToProcess());
        log.info("Processing {} users", proposedNotifications.size());
        Collection<LearnerRecordEvent> events = cslService.getCompletedLearnerRecordEvents(proposedNotifications.keySet(), proposedNotifications.getCourses().keySet(), proposedNotifications.getEarliestLearningPeriod());
        proposedNotifications.filterByLearnerRecordEvents(events);
        Map<String, String> uidToEmailMap = identityService.getUidToEmailMap(proposedNotifications.keySet());
        requiredLearningReminderNotificationService.sendNotifications(jobExecution, proposedNotifications, uidToEmailMap);
        log.info("Deleting {} users from proposed notifications", proposedNotifications.size());
        organisationReminderService.deleteProposedReminders(proposedNotifications.keySet());
    }
}
