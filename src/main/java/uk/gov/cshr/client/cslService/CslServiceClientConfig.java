package uk.gov.cshr.client.cslService;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "csl-service")
@Validated
public record CslServiceClientConfig(
        @NotNull
        String getRequiredLearningUrl,
        @NotNull
        String getOrganisationalUnitsUrl,
        @NotNull
        String getFormattedOrganisationNames,
        @NotNull
        String getRequiredLearningMapUrl,
        @NotNull
        String getUserLearningUrl,
        @NotNull
        String getDetailedLearningUrl,
        @NotNull
        String queryLearnerRecordEventsUrl,
        @NotNull
        Integer queryLearnerRecordEventsMaxPageSize
) {
}
