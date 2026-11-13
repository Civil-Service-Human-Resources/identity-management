package uk.gov.cshr.job.repository.requiredLearningReminders;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.gov.cshr.job.entity.requiredLearningReminders.RequiredLearningReminderNotification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;

public interface RequiredLearningReminderNotificationRepository extends JpaRepository<RequiredLearningReminderNotification, Integer> {

    Collection<RequiredLearningReminderNotification> findByJobNotification_UserIdInAndCourseIdInAndJobNotification_SentTimestampGreaterThanEqual(Collection<String> userIds, Collection<String> courseIds, LocalDateTime sentTimestamp);

    default Collection<RequiredLearningReminderNotification> getSentReminders(Collection<String> uids, Collection<String> courseIds, LocalDate forDate) {
        return findByJobNotification_UserIdInAndCourseIdInAndJobNotification_SentTimestampGreaterThanEqual(uids, courseIds, forDate.atStartOfDay());
    }
}
