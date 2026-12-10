package uk.gov.cshr.domain.jobs.requiredLearningReminders;

import lombok.Getter;
import uk.gov.cshr.job.entity.requiredLearningReminders.ProposedReminder;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderCourse;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


@Getter
public class ProposedNotificationMap extends HashMap<String, ProposedReminder> {

    private final Collection<ReminderCourse> courses;

    public ProposedNotificationMap(Map<String, ProposedReminder> userReminderMap, Collection<ReminderCourse> courses) {
        super(userReminderMap);
        this.courses = courses;
    }

    public Map<String, String> getCourseIdToTitleMap() {
        return courses.stream().collect(Collectors.toMap(ReminderCourse::getCourseId, ReminderCourse::getCourseTitle));
    }

    public void filterByCourseCompletions(Map<String, Map<String, LocalDateTime>> events) {
        Set<String> keysToRemove = new HashSet<>();
        for (String userId : keySet()) {
            Map<String, LocalDateTime> userCompletions = events.getOrDefault(userId, new HashMap<>());
            Map<Integer, Collection<String>> userDeadlineMap = new HashMap<>();
            courses.forEach(course -> {
                LocalDateTime completionDate = userCompletions.get(course.getCourseId());
                if (completionDate == null || completionDate.isBefore(course.getLearningPeriodStart())) {
                    userDeadlineMap.computeIfAbsent(course.getDaysToDeadline(), _ -> new ArrayList<>())
                            .add(course.getCourseId());
                }
            });

            if (!userDeadlineMap.isEmpty()) {
                get(userId).setDeadlineMap(userDeadlineMap);
            } else {
                keysToRemove.add(userId);
            }
        }
        keysToRemove.forEach(this::remove);
    }
}
