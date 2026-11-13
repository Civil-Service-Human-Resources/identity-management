package uk.gov.cshr.job.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.gov.cshr.job.entity.JobNotificationType;

import java.util.Optional;

public interface JobNotificationTypeRepository extends JpaRepository<JobNotificationType, Integer> {

    Optional<JobNotificationType> findByNotificationType(String notificationType);

    default JobNotificationType findByJobType(uk.gov.cshr.domain.jobs.JobNotificationType jobNotificationType) {
        return findByNotificationType(jobNotificationType.getType())
                .orElseThrow(() -> new RuntimeException("Job notification type " + jobNotificationType.getType() + " not found"));
    }

}
