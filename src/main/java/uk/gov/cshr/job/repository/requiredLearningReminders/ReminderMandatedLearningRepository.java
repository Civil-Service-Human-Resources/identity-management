package uk.gov.cshr.job.repository.requiredLearningReminders;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderMandatedLearning;

public interface ReminderMandatedLearningRepository extends JpaRepository<ReminderMandatedLearning, Integer> {
}
