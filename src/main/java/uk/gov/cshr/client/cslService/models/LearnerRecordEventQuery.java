package uk.gov.cshr.client.cslService.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Builder
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LearnerRecordEventQuery {
    List<String> eventTypes;
    Collection<String> userIds;
    Collection<String> resourceIds;
    LocalDateTime before;
    LocalDateTime after;
}
