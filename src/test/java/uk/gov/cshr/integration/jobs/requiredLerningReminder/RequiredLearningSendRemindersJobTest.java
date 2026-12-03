package uk.gov.cshr.integration.jobs.requiredLerningReminder;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import uk.gov.cshr.domain.jobs.JobType;
import uk.gov.cshr.identity.entity.Identity;
import uk.gov.cshr.identity.repository.IdentityRepository;
import uk.gov.cshr.integration.IntegrationTestBase;
import uk.gov.cshr.job.entity.JobExecution;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderOrganisation;
import uk.gov.cshr.job.repository.requiredLearningReminders.ProposedReminderRepository;
import uk.gov.cshr.job.repository.requiredLearningReminders.ReminderOrganisationRepository;
import uk.gov.cshr.job.repository.requiredLearningReminders.RequiredLearningReminderNotificationRepository;
import uk.gov.cshr.service.jobs.JobRunner;
import uk.gov.cshr.service.jobs.JobService;
import uk.gov.cshr.service.jobs.requiredLearningReminders.sendReminders.RequiredLearningReminderSendRemindersJob;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

public class RequiredLearningSendRemindersJobTest extends IntegrationTestBase {

    /**
     * Mock out the identity repository because identity flyway scripts are in the identity service
     */
    @MockitoBean
    private IdentityRepository identityRepository;

    @Autowired
    private RequiredLearningReminderSendRemindersJob sendRemindersJob;

    @Autowired
    private JobRunner jobRunner;

    @Autowired
    private ProposedReminderRepository repository;

    @Autowired
    private RequiredLearningJobTestData requiredLearningJobTestData;
    @Autowired
    private JobService jobService;
    @Autowired
    private ReminderOrganisationRepository reminderOrganisationRepository;
    @Autowired
    private RequiredLearningReminderNotificationRepository requiredLearningReminderNotificationRepository;

    @AfterEach
    public void after() {
        reminderOrganisationRepository.deleteAll();
    }

    private Identity createIdentity(String uid) {
        Identity i = new Identity();
        i.setUid(uid);
        i.setEmail(String.format("%s@email.com", uid));
        return i;
    }

    @Test
    @Transactional
    public void testRun() {
        Collection<String> uids = List.of("uid1", "uid3", "uid4", "uid5", "uid6");
        when(identityRepository.findAllByUidIn(argThat(list ->
                list != null && list.size() == uids.size() && list.containsAll(uids)
        ))).thenReturn(uids.stream().map(this::createIdentity).toList());
        JobExecution findCoursesJob = jobService.createJob(JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_COURSES);
        Collection<ReminderOrganisation> orgs = reminderOrganisationRepository.saveAll(requiredLearningJobTestData.generateReminderOrganisations(findCoursesJob));
        JobExecution findUsersJob = jobService.createJob(JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_USERS);
        orgs.forEach(o -> {
            if (o.getOrganisationId() == 3) {
                requiredLearningJobTestData.generateProposedReminders(findUsersJob, o);
            }
        });
        requiredLearningJobTestData.generateGetLearnerRecordEventStubs();
        requiredLearningJobTestData.generateNotificationStubs();
        jobRunner.run(sendRemindersJob);
        assertEquals(0, repository.findAll().size());
        Map<String, Collection<String>> reminderMap = new HashMap<>();
        requiredLearningReminderNotificationRepository.findAll()
                .forEach(n -> {
                    Collection<String> courseIds = reminderMap.getOrDefault(n.getUserId(), new ArrayList<>());
                    courseIds.add(n.getCourseId());
                    reminderMap.put(n.getUserId(), courseIds);
                });
        assertNull(reminderMap.get("uid2"));
        assertArrayEquals(new String[]{"course1", "course2"}, reminderMap.get("uid6").toArray());
        assertArrayEquals(new String[]{"course1"}, reminderMap.get("uid4").toArray());
        assertArrayEquals(new String[]{"course1", "course2"}, reminderMap.get("uid5").toArray());
        assertArrayEquals(new String[]{"course1", "course2"}, reminderMap.get("uid3").toArray());
        assertArrayEquals(new String[]{"course1", "course2"}, reminderMap.get("uid1").toArray());
    }

    @Test
    public void testNoData() {
        assertDoesNotThrow(() -> jobRunner.run(sendRemindersJob));
    }

}
