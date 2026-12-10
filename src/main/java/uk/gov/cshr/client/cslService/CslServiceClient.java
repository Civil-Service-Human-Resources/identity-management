package uk.gov.cshr.client.cslService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.RequestEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;
import uk.gov.cshr.client.IHttpClient;
import uk.gov.cshr.client.cslService.models.*;
import uk.gov.cshr.domain.learning.Learning;
import uk.gov.cshr.domain.learning.UserLearningResponse;
import uk.gov.cshr.service.cslService.models.GetOptionalLearningRecordParams;
import uk.gov.cshr.service.csrs.FormattedOrganisationalUnitNames;

import java.util.Collection;

@Component
@Slf4j
public class CslServiceClient implements ICslServiceClient {

    private final IHttpClient httpClient;
    private final CslServiceClientConfig config;

    public CslServiceClient(@Qualifier("cslServiceHttpClient") IHttpClient httpClient, CslServiceClientConfig config) {
        this.httpClient = httpClient;
        this.config = config;
    }

    public Learning getRequiredLearningForUser(String uid) {
        String url = String.format("%s/%s", config.getRequiredLearningUrl(), uid);
        return getLearning(url);
    }

    private Learning getLearning(String url) {
        RequestEntity<Void> requestEntity = RequestEntity.get(url).build();
        try {
            return httpClient.executeRequest(requestEntity, Learning.class);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().equals(HttpStatusCode.valueOf(404))) {
                return null;
            }
            throw e;
        }
    }

    public UserLearningResponse getOtherLearningForUser(String uid, GetOptionalLearningRecordParams params) {
        String url = UriComponentsBuilder.fromPath(String.format("%s/%s", config.getUserLearningUrl(), uid))
                .queryParam("page", params.getPage())
                .queryParam("size", params.getSize())
                .queryParam("q", params.getQ())
                .queryParam("sort", params.getSortDirection()).toUriString();
        RequestEntity<Void> requestEntity = RequestEntity.get(url).build();
        try {
            return httpClient.executeRequest(requestEntity, UserLearningResponse.class);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().equals(HttpStatusCode.valueOf(404))) {
                return null;
            }
            throw e;
        }
    }

    public Learning getDetailedLearningForUser(String uid, String courseId) {
        String url = String.format("%s/%s?courses=%s", config.getDetailedLearningUrl(), uid, courseId);
        return getLearning(url);
    }

    public GetOrganisationalUnits getOrganisationalUnitOverviews(GetOrganisationUnitsFilter params) {
        String url = UriComponentsBuilder.fromPath(config.getOrganisationalUnitsUrl())
                .queryParam("organisationId", String.join(",", params.getOrganisationId().stream().map(Object::toString).toList()))
                .toUriString();
        RequestEntity<Void> requestEntity = RequestEntity.get(url).build();
        return httpClient.executeRequest(requestEntity, GetOrganisationalUnits.class);
    }

    public FormattedOrganisationalUnitNames getFormattedOrganisationNames() {
        RequestEntity<Void> requestEntity = RequestEntity.get(config.getFormattedOrganisationNames()).build();
        try {
            return httpClient.executeRequest(requestEntity, FormattedOrganisationalUnitNames.class);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().equals(HttpStatusCode.valueOf(404))) {
                return null;
            }
            throw e;
        }
    }

    @Override
    public RequiredLearningCourseMapResponse getRequiredLearningMap(String dueBy) {
        String url = UriComponentsBuilder.fromPath(config.getRequiredLearningMapUrl())
                .queryParam("dueBy", dueBy).toUriString();
        RequestEntity<Void> requestEntity = RequestEntity.get(url).build();
        return httpClient.executeRequest(requestEntity, RequiredLearningCourseMapResponse.class);
    }

    @Override
    public Collection<LearnerRecordEvent> queryLearnerRecordEvents(LearnerRecordEventQuery query) {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromPath(config.queryLearnerRecordEventsUrl());
        return httpClient.postPaginatedRequest(LearnerRecordEventPagedResponse.class, uriBuilder, config.queryLearnerRecordEventsMaxPageSize(), query);
    }

}
