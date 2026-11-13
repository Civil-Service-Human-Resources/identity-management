package uk.gov.cshr.domain.jobs.requiredLearningReminders;

import java.time.LocalDateTime;

public record CourseWithLearningPeriod(String id, String title, LocalDateTime learningPeriodStart,
                                       Integer daysUntilLearningPeriodEnd) {

}
