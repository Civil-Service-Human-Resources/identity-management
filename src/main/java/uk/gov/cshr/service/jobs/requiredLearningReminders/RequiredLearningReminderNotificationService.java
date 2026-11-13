package uk.gov.cshr.service.jobs.requiredLearningReminders;

import org.springframework.stereotype.Service;
import uk.gov.cshr.domain.jobs.JobNotificationType;
import uk.gov.cshr.domain.jobs.requiredLearningReminders.ProposedNotificationMap;
import uk.gov.cshr.job.entity.JobExecution;
import uk.gov.cshr.job.entity.JobNotification;
import uk.gov.cshr.job.entity.requiredLearningReminders.RequiredLearningReminderNotification;
import uk.gov.cshr.job.repository.requiredLearningReminders.RequiredLearningReminderNotificationRepository;
import uk.gov.cshr.notifications.dto.MessageDto;
import uk.gov.cshr.notifications.service.MessageService;
import uk.gov.cshr.notifications.service.NotificationService;
import uk.gov.cshr.service.jobs.JobNotificationService;
import uk.gov.cshr.utils.IUtilService;
import uk.gov.cshr.utils.UtilService;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

@Service
public class RequiredLearningReminderNotificationService {

    private final JobNotificationService jobNotificationService;
    private final RequiredLearningReminderNotificationRepository repository;
    private final MessageService messageService;
    private final NotificationService notificationService;
    private final IUtilService utilService;

    public RequiredLearningReminderNotificationService(JobNotificationService jobNotificationService, RequiredLearningReminderNotificationRepository repository, MessageService messageService, NotificationService notificationService, UtilService utilService) {
        this.jobNotificationService = jobNotificationService;
        this.repository = repository;
        this.messageService = messageService;
        this.notificationService = notificationService;
        this.utilService = utilService;
    }

    public Collection<RequiredLearningReminderNotification> getSentRemindersByUserIdForToday(Collection<String> uids, Collection<String> courseIds) {
        LocalDate today = utilService.getNowDate();
        return repository.getSentReminders(uids, courseIds, today);
    }

    public void sendNotifications(JobExecution job, ProposedNotificationMap proposedNotifications, Map<String, String> uidToEmailMap) {
        Map<String, String> courseIdToTitleMap = proposedNotifications.getCourseIdToTitleMap();
        proposedNotifications.forEach((userId, reminder) -> Optional.ofNullable(uidToEmailMap.get(reminder.uid()))
                .ifPresent(email -> {
                    reminder.deadlineToCourseIds()
                            .forEach((deadlineDays, courseIds) -> {
                                MessageDto message = messageService.createRequiredLearningDueMessage(deadlineDays,
                                        courseIds.stream().map(courseIdToTitleMap::get).toList(), email);
                                if (notificationService.send(message)) {
                                    JobNotification notification = jobNotificationService.createAndStoreNotification(job, userId, JobNotificationType.REQUIRED_LEARNING_DUE);
                                    Collection<RequiredLearningReminderNotification> rlNotifications = courseIds.stream().map(courseId -> new RequiredLearningReminderNotification(notification, courseId))
                                            .toList();
                                    repository.saveAll(rlNotifications);
                                }
                            });
                }));
    }

}
