package uk.gov.cshr.domain.jobs.requiredLearningReminders;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import uk.gov.cshr.client.cslService.models.LearnerRecordEvent;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderCourse;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderOrganisation;
import uk.gov.cshr.job.entity.requiredLearningReminders.RequiredLearningReminderNotification;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


@Getter
public class ProposedNotificationMap extends HashMap<String, ProposedRequiredLearningReminder> {

    private final Map<String, ReminderCourse> courses;

    public ProposedNotificationMap(Map<String, ReminderCourse> courses) {
        super();
        this.courses = courses;
    }

    public void filterOutReminders(Collection<RequiredLearningReminderNotification> sentRemindersByUserId) {
        sentRemindersByUserId.forEach(reminder -> {
            String userId = reminder.getUserId();
            Optional.ofNullable(get(userId))
                    .ifPresent(proposedReminder -> {
                        proposedReminder.removeCourse(courses.get(reminder.getCourseId()).getDaysToDeadline(), reminder.getCourseId());
                        if (proposedReminder.deadlineToCourseIds().isEmpty()) {
                            remove(userId);
                        }
                    });
        });
    }

    public Map<Integer, Collection<String>> createDeadlineMap() {
        Map<Integer, Collection<String>> deadlineMap = new HashMap<>();
        getCourses().values().forEach(course -> {
            Collection<String> courseIds = deadlineMap.getOrDefault(course.getDaysToDeadline(), new ArrayList<>());
            courseIds.add(course.getCourseId());
            deadlineMap.put(course.getDaysToDeadline(), courseIds);
        });
        return deadlineMap;
    }

    public static ProposedNotificationMap build(ReminderOrganisation reminderOrganisation) {
        ProposedNotificationMap map = new ProposedNotificationMap(reminderOrganisation.getCoursesAsMap());
        reminderOrganisation.getUserUids().forEach(uid -> map.put(uid, new ProposedRequiredLearningReminder(uid, map.createDeadlineMap())));
        return map;
    }

    public ProposedNotificationMap filterByUserCount(@NotNull Integer usersToProcess) {
        ProposedNotificationMap newMap = new ProposedNotificationMap(courses);
        new ArrayList<>(keySet()).subList(0, Math.min(usersToProcess, size()))
                .forEach(uid -> newMap.put(uid, get(uid)));
        return newMap;
    }

    public void filterByLearnerRecordEvents(Collection<LearnerRecordEvent> events) {
        events.forEach(lre -> Optional.ofNullable(get(lre.getLearnerId()))
                .ifPresent(proposedReminder -> Optional.ofNullable(courses.get(lre.getResourceId()))
                        .ifPresent(learningPeriod -> {
                            if (learningPeriod.getLearningPeriodStart().isBefore(lre.getEventTimestamp())) {
                                proposedReminder.removeCourse(learningPeriod.getDaysToDeadline(), lre.getResourceId());
                                if (proposedReminder.deadlineToCourseIds().isEmpty()) {
                                    remove(lre.getLearnerId());
                                }
                            }
                        })));
    }

    public LocalDateTime getEarliestLearningPeriod() {
        return courses.values().stream().map(ReminderCourse::getLearningPeriodStart).min(LocalDateTime::compareTo).stream().findFirst()
                .orElse(LocalDateTime.of(2000, 1, 1, 0, 0));
    }

    public Map<String, String> getCourseIdToTitleMap() {
        return courses.values().stream().collect(Collectors.toMap(ReminderCourse::getCourseId, ReminderCourse::getCourseTitle));
    }
}
