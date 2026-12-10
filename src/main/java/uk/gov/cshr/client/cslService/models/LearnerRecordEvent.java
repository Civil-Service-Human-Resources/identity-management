package uk.gov.cshr.client.cslService.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class LearnerRecordEvent implements Serializable {

    private String resourceId;
    private String learnerId;
    private LocalDateTime eventTimestamp;

}
