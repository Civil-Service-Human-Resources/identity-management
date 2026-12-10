package uk.gov.cshr.service.jobs.requiredLearningReminders.findCourses;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import uk.gov.cshr.service.jobs.BaseJobConfig;

import java.util.Collection;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "jobs.required-learning-notification.find-courses")
public class RequiredLearningReminderProducerFindCoursesConfiguration extends BaseJobConfig {

    @NotNull
    private Collection<Integer> daysToRemind;

}
