package uk.gov.cshr.service.jobs.requiredLearningReminders.findUsers;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import uk.gov.cshr.service.jobs.BaseJobConfig;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "jobs.required-learning-notification.find-users")
public class RequiredLearningReminderFindUsersJobConfiguration extends BaseJobConfig {

}
