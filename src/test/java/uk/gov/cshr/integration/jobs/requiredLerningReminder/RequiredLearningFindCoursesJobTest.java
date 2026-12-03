package uk.gov.cshr.integration.jobs.requiredLerningReminder;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import uk.gov.cshr.integration.IntegrationTestBase;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderMandatedLearning;
import uk.gov.cshr.job.repository.requiredLearningReminders.ReminderMandatedLearningRepository;
import uk.gov.cshr.job.repository.requiredLearningReminders.ReminderOrganisationRepository;
import uk.gov.cshr.service.jobs.JobRunner;
import uk.gov.cshr.service.jobs.requiredLearningReminders.findCourses.RequiredLearningReminderFindCoursesJob;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class RequiredLearningFindCoursesJobTest extends IntegrationTestBase {

    @Autowired
    private RequiredLearningReminderFindCoursesJob job;

    @Autowired
    private ReminderOrganisationRepository organisationRepository;

    @Autowired
    private JobRunner jobRunner;

    @Autowired
    private ReminderMandatedLearningRepository repository;

    @Autowired
    private RequiredLearningJobTestData requiredLearningJobTestData;

    @AfterEach
    public void after() {
        repository.deleteAll();
        organisationRepository.deleteAll();
    }

    @Test
    @Transactional
    public void testGenerateOrganisationActionRows() {
        requiredLearningJobTestData.generateGetMandatedLearningStub();
        jobRunner.run(job);
        List<ReminderMandatedLearning> all = repository.findAll();
        assertEquals(6, all.size());

        Map<String, LocalDateTime> resultMap = new HashMap<>();

        all.forEach(row -> resultMap.put(String.format("%s:%s", row.getCourse().getCourseId(), row.getOrganisation().getOrganisationId()), row.getCourse().getLearningPeriodStart()));

        LocalDateTime explp1Start = LocalDateTime.of(2022, 1, 1, 0, 0, 0);
        LocalDateTime explp2Start = LocalDateTime.of(2021, 1, 1, 0, 0, 0);

        assertEquals(explp1Start, resultMap.get("course1:3"));
        assertEquals(explp1Start, resultMap.get("course1:4"));
        assertEquals(explp2Start, resultMap.get("course1:5"));
        assertEquals(explp1Start, resultMap.get("course2:3"));
        assertEquals(explp1Start, resultMap.get("course2:4"));
        assertEquals(explp1Start, resultMap.get("course2:5"));
    }

    @Test
    public void testNoRowsGeneratedForExistingRows() {
        requiredLearningJobTestData.generateGetMandatedLearningStub();
        jobRunner.run(job);
        jobRunner.run(job);
        List<ReminderMandatedLearning> all = repository.findAll();
        assertEquals(6, all.size());
    }

    @Test
    public void testNoData() {
        requiredLearningJobTestData.generateGetMandatedLearningStubEmptyResponse();
        assertDoesNotThrow(() -> jobRunner.run(job));
    }
}
