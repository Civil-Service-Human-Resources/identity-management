package uk.gov.cshr.job.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.gov.cshr.job.entity.JobNotification;

public interface JobNotificationRepository extends JpaRepository<JobNotification, Integer> {


}
