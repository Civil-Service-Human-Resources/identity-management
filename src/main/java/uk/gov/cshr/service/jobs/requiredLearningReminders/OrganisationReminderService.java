package uk.gov.cshr.service.jobs.requiredLearningReminders;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uk.gov.cshr.client.cslService.models.RequiredLearningCourseMapResponse;
import uk.gov.cshr.domain.jobs.requiredLearningReminders.ProposedNotificationMap;
import uk.gov.cshr.job.entity.JobExecution;
import uk.gov.cshr.job.entity.requiredLearningReminders.ProposedReminder;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderOrganisation;
import uk.gov.cshr.job.entity.requiredLearningReminders.RequiredLearningReminderNotification;
import uk.gov.cshr.job.repository.requiredLearningReminders.ProposedReminderRepository;
import uk.gov.cshr.job.repository.requiredLearningReminders.ReminderOrganisationRepository;
import uk.gov.cshr.service.cslService.CslService;
import uk.gov.cshr.utils.IUtilService;

import java.time.LocalDate;
import java.util.*;

@Service
@Slf4j
public class OrganisationReminderService {

    private final ReminderOrganisationFactory reminderOrganisationFactory;
    private final ReminderOrganisationRepository reminderOrganisationRepository;
    private final ProposedReminderRepository proposedReminderRepository;
    private final CslService cslService;
    private final IUtilService utilService;

    public OrganisationReminderService(ReminderOrganisationFactory reminderOrganisationFactory, ReminderOrganisationRepository organisationUnitActionRepository, ProposedReminderRepository proposedReminderRepository, CslService cslService, IUtilService utilService) {
        this.reminderOrganisationFactory = reminderOrganisationFactory;
        this.reminderOrganisationRepository = organisationUnitActionRepository;
        this.proposedReminderRepository = proposedReminderRepository;
        this.cslService = cslService;
        this.utilService = utilService;
    }

    public ReminderOrganisation fetchReminderOrganisationForUnprocessedUsers() {
        ReminderOrganisation reminderOrganisation = reminderOrganisationRepository.findFirstByProposedRemindersNotEmpty();
        if (reminderOrganisation.getProposedReminders().isEmpty()) {
            log.info("No users found for department {}. Skipping", reminderOrganisation.getOrganisationId());
            return null;
        }
        log.info("Found {} users", reminderOrganisation.getProposedReminders().size());
        return reminderOrganisation;
//        return ProposedNotificationMap.build(reminderOrganisation);
    }

    public Collection<ReminderOrganisation> fetchAndStoreOrganisationReminderActions(JobExecution job, Integer daysToDeadline) {
        Collection<ReminderOrganisation> actions = new ArrayList<>();
        LocalDate now = utilService.getNowDate();
        LocalDate dueDate = now.plusDays(daysToDeadline);
        for (ReminderOrganisation reminderOrganisation : reminderOrganisationRepository.findByJobExecution_StartTimestampAfter(now.atStartOfDay())) {
            if (reminderOrganisation.getMandatedLearning()
                    .stream().anyMatch(reminderMandatedLearning -> reminderMandatedLearning.getCourse().getDaysToDeadline().equals(daysToDeadline))) {
                log.info("Job has already been run for the current daysToDealine {}. Skipping", daysToDeadline);
                return actions;
            }
        }
        RequiredLearningCourseMapResponse requiredCourses = cslService.getRequiredLearningMap(dueDate);
        Collection<ReminderOrganisation> organisations = reminderOrganisationFactory.createReminderOrganisations(job, requiredCourses, daysToDeadline);
        reminderOrganisationRepository.saveAll(organisations);
        return actions;
    }

    public ReminderOrganisation fetchUnprocessedRemindersForOrganisation() {
        return reminderOrganisationRepository.findFirstByProcessedJobExecutionNull();
    }

    public void storeUidsForOrganisation(JobExecution job, ReminderOrganisation reminderOrganisation, Collection<String> uids) {
        Collection<ProposedReminder> proposedReminders = uids.stream().map(uid -> new ProposedReminder(reminderOrganisation, uid)).toList();
        reminderOrganisation.getProposedReminders().addAll(proposedReminders);
        reminderOrganisation.setProcessedJobExecution(job);
        reminderOrganisationRepository.save(reminderOrganisation);
    }

    public void deleteProposedReminders(ReminderOrganisation reminderOrganisation, ProposedNotificationMap proposedNotifications) {
        reminderOrganisation.getProposedReminders().removeIf(p -> proposedNotifications.containsKey(p.getUserUid()));
        reminderOrganisationRepository.save(reminderOrganisation);
    }

    public ReminderOrganisation filterBySentNotifications(ReminderOrganisation reminderOrganisation, Collection<RequiredLearningReminderNotification> sentRemindersByUserId) {
        Map<String, Collection<String>> sentReminderMap = new HashMap<>();
        sentRemindersByUserId.forEach(requiredLearningReminderNotification -> {
            Collection<String> userReminderCourseIds = sentReminderMap.getOrDefault(requiredLearningReminderNotification.getUserId(), new ArrayList<>());
            userReminderCourseIds.add(requiredLearningReminderNotification.getCourseId());
            sentReminderMap.put(requiredLearningReminderNotification.getUserId(), userReminderCourseIds);
        });
        Collection<String> courseIds = reminderOrganisation.getCourseIds();
        reminderOrganisation.getProposedReminders()
                .removeIf(p -> sentReminderMap.getOrDefault(p.getUserUid(), Set.of()).containsAll(courseIds));
        return reminderOrganisationRepository.save(reminderOrganisation);
    }

    public ReminderOrganisation filterByProposedReminders(ReminderOrganisation reminderOrganisation, Collection<ProposedReminder> proposedReminders) {
        reminderOrganisation.getProposedReminders().removeIf(p -> !proposedReminders.contains(p));
        return reminderOrganisationRepository.save(reminderOrganisation);
    }
}
