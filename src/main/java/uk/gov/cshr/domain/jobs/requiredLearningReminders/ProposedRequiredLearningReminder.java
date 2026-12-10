package uk.gov.cshr.domain.jobs.requiredLearningReminders;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public record ProposedRequiredLearningReminder(String uid,
                                               Map<Integer, Collection<String>> deadlineToCourseIds) {

    public void removeCourse(Integer deadlineDays, String courseId) {
        Optional.ofNullable(deadlineToCourseIds.get(deadlineDays))
                .ifPresent(courseIds -> {
                    courseIds.remove(courseId);
                    if (courseIds.isEmpty()) {
                        deadlineToCourseIds.remove(deadlineDays);
                    } else {
                        deadlineToCourseIds.put(deadlineDays, courseIds);
                    }
                });
    }

}
