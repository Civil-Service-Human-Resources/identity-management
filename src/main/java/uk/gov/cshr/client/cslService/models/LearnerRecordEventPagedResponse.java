package uk.gov.cshr.client.cslService.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import uk.gov.cshr.client.model.PagedResponse;

@Getter
@Setter
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LearnerRecordEventPagedResponse extends PagedResponse<LearnerRecordEvent> {
}
