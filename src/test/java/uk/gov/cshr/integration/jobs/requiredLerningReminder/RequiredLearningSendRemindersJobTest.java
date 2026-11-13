package uk.gov.cshr.integration.jobs.requiredLerningReminder;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import uk.gov.cshr.identity.entity.Identity;
import uk.gov.cshr.identity.repository.IdentityRepository;
import uk.gov.cshr.integration.IntegrationTestBase;
import uk.gov.cshr.job.repository.requiredLearningReminders.ProposedReminderRepository;
import uk.gov.cshr.service.jobs.JobRunner;
import uk.gov.cshr.service.jobs.requiredLearningReminders.findCourses.RequiredLearningReminderFindCoursesJob;
import uk.gov.cshr.service.jobs.requiredLearningReminders.findUsers.RequiredLearningReminderFindUsersJob;
import uk.gov.cshr.service.jobs.requiredLearningReminders.sendReminders.RequiredLearningReminderSendRemindersJob;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

public class RequiredLearningSendRemindersJobTest extends IntegrationTestBase {

    /**
     * Mock out the identity repository because identity flyway scripts are in the identity service
     */
    @MockitoBean
    private IdentityRepository identityRepository;

    @Autowired
    private RequiredLearningReminderFindCoursesJob findCoursesJob;

    @Autowired
    private RequiredLearningReminderFindUsersJob findUsersJob;

    @Autowired
    private RequiredLearningReminderSendRemindersJob sendRemindersJob;

    @Autowired
    private JobRunner jobRunner;

    @Autowired
    private ProposedReminderRepository repository;

    @Autowired
    private RequiredLearningJobTestData requiredLearningJobTestData;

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
        requiredLearningJobTestData.generateStubs();
        jobRunner.run(findCoursesJob);
        jobRunner.run(findUsersJob);
        jobRunner.run(sendRemindersJob);
        assertEquals(0, repository.findAll().size());
    }

}
