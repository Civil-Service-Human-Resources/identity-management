package uk.gov.cshr.job.repository.requiredLearningReminders;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderOrganisation;

import java.time.LocalDateTime;
import java.util.List;

public interface ReminderOrganisationRepository extends JpaRepository<ReminderOrganisation, Integer> {

    ReminderOrganisation findFirstByProcessedJobExecutionNull();

    ReminderOrganisation findFirstByProposedRemindersNotEmpty();

    List<ReminderOrganisation> findByJobExecution_StartTimestampAfter(LocalDateTime startTimestamp);

}
