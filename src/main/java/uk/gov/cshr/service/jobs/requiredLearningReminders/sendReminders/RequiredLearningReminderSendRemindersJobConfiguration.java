package uk.gov.cshr.service.jobs.requiredLearningReminders.sendReminders;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import uk.gov.cshr.service.jobs.BaseJobConfig;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "jobs.required-learning-notification.send-reminders")
public class RequiredLearningReminderSendRemindersJobConfiguration extends BaseJobConfig {

    @NotNull
    private Integer usersToProcess;

}
