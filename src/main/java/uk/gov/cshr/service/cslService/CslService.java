package uk.gov.cshr.service.cslService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uk.gov.cshr.client.cslService.ICslServiceClient;
import uk.gov.cshr.client.cslService.models.*;
import uk.gov.cshr.domain.learning.Learning;
import uk.gov.cshr.domain.learning.UserLearningResponse;
import uk.gov.cshr.service.cslService.models.GetOptionalLearningRecordParams;
import uk.gov.cshr.service.csrs.FormattedOrganisationalUnitNames;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Slf4j
public class CslService {

    private final ICslServiceClient client;

    public CslService(ICslServiceClient client) {
        this.client = client;
    }

    public Learning getRequiredLearningForUser(String uid) {
        return client.getRequiredLearningForUser(uid);
    }

    public UserLearningResponse getOtherLearningForUser(String uid, GetOptionalLearningRecordParams params) {
        return client.getOtherLearningForUser(uid, params);
    }

    public Learning getDetailedLearningForUser(String uid, String courseId) {
        return client.getDetailedLearningForUser(uid, courseId);
    }

    public FormattedOrganisationalUnitNames getAllFormattedOrganisationNames() {
        return client.getFormattedOrganisationNames();
    }

    public Collection<OrganisationalUnitOverview> getOrganisationOverviewsForIds(Collection<Integer> organisationIds) {
        GetOrganisationUnitsFilter params = new GetOrganisationUnitsFilter(organisationIds);
        return client.getOrganisationalUnitOverviews(params).getOrganisationalUnits().stream().toList();
    }

    public Map<String, Map<String, LocalDateTime>> getCompletedLearnerRecordEventsAsMap(Set<String> userIds, Collection<String> courseIds, LocalDateTime earliestLearningPeriod) {
        Map<String, Map<String, LocalDateTime>> userToCourseCompletionMap = new HashMap<>();
        getCompletedLearnerRecordEvents(userIds, courseIds, earliestLearningPeriod).forEach(lre -> {
            Map<String, LocalDateTime> completionMap = userToCourseCompletionMap.getOrDefault(lre.getLearnerId(), new HashMap<>());
            completionMap.put(lre.getResourceId(), lre.getEventTimestamp());
            userToCourseCompletionMap.put(lre.getLearnerId(), completionMap);
        });
        return userToCourseCompletionMap;
    }

    public Collection<LearnerRecordEvent> getCompletedLearnerRecordEvents(Set<String> userIds, Collection<String> courseIds, LocalDateTime earliestLearningPeriod) {
        LearnerRecordEventQuery query = LearnerRecordEventQuery.builder()
                .after(earliestLearningPeriod)
                .resourceIds(courseIds)
                .eventTypes(List.of("COMPLETE_COURSE"))
                .userIds(userIds).build();
        return client.queryLearnerRecordEvents(query);
    }

    public RequiredLearningCourseMapResponse getRequiredLearningMap(LocalDate dueDate) {
        return client.getRequiredLearningMap(dueDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
    }
}
