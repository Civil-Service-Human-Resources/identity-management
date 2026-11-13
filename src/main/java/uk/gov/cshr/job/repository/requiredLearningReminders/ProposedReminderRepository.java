package uk.gov.cshr.job.repository.requiredLearningReminders;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.gov.cshr.job.entity.requiredLearningReminders.ProposedReminder;

import java.util.Collection;

public interface ProposedReminderRepository extends JpaRepository<ProposedReminder, Integer> {

    void deleteByUserUidIn(Collection<String> userUids);
}
