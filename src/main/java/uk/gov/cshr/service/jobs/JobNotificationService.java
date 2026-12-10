package uk.gov.cshr.service.jobs;

import org.springframework.stereotype.Service;
import uk.gov.cshr.domain.jobs.JobNotificationType;
import uk.gov.cshr.job.entity.JobExecution;
import uk.gov.cshr.job.entity.JobNotification;
import uk.gov.cshr.job.repository.JobNotificationRepository;
import uk.gov.cshr.job.repository.JobNotificationTypeRepository;
import uk.gov.cshr.utils.IUtilService;

import java.time.LocalDateTime;

@Service
public class JobNotificationService {

    private final JobNotificationTypeRepository jobNotificationTypeRepository;
    private final JobNotificationRepository jobNotificationRepository;
    private final IUtilService utilService;

    public JobNotificationService(JobNotificationTypeRepository jobNotificationTypeRepository, JobNotificationRepository jobNotificationRepository, IUtilService utilService) {
        this.jobNotificationTypeRepository = jobNotificationTypeRepository;
        this.jobNotificationRepository = jobNotificationRepository;
        this.utilService = utilService;
    }

    public JobNotification createNotification(JobExecution jobExecution, String userId, JobNotificationType type) {
        LocalDateTime now = utilService.getNowDateTime();
        uk.gov.cshr.job.entity.JobNotificationType notificationType = jobNotificationTypeRepository.findByJobType(type);
        return new JobNotification(jobExecution, notificationType, now, userId);
    }

    public JobNotification createAndStoreNotification(JobExecution jobExecution, String userId, JobNotificationType type) {
        return jobNotificationRepository.save(createNotification(jobExecution, userId, type));
    }
}
