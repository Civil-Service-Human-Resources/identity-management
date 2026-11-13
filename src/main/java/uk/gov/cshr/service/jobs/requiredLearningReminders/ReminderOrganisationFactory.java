package uk.gov.cshr.service.jobs.requiredLearningReminders;

import org.springframework.stereotype.Service;
import uk.gov.cshr.client.cslService.models.RequiredLearningCourseMapResponse;
import uk.gov.cshr.job.entity.JobExecution;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderCourse;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderMandatedLearning;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderOrganisation;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Service
public class ReminderOrganisationFactory {

    public Collection<ReminderOrganisation> createReminderOrganisations(JobExecution job, RequiredLearningCourseMapResponse requiredCourses,
                                                                        Integer daysToDeadline) {
        Map<Integer, ReminderOrganisation> organisations = new HashMap<>();
        requiredCourses.forEach((courseId, learningPeriods) -> learningPeriods.getLearningPeriods().values().forEach(lp -> {
            ReminderCourse course = new ReminderCourse(courseId, learningPeriods.getTitle(), lp.getLearningPeriodStartTimestamp(), daysToDeadline);
            lp.getOrganisationIds().forEach(orgId -> {
                ReminderOrganisation organisation = organisations.computeIfAbsent(orgId, id -> new ReminderOrganisation(job, id));
                ReminderMandatedLearning mandatedLearning = new ReminderMandatedLearning(organisation, course);
                organisation.getMandatedLearning().add(mandatedLearning);
            });
        }));
        return organisations.values();
    }

}
