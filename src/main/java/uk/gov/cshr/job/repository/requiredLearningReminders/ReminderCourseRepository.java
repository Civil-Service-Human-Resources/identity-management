package uk.gov.cshr.job.repository.requiredLearningReminders;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderCourse;

public interface ReminderCourseRepository extends JpaRepository<ReminderCourse, Integer> {
}
