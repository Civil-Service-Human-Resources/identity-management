package uk.gov.cshr.utils.data.learnerRecord;

import lombok.Getter;
import uk.gov.cshr.utils.data.BaseJsonBuilder;

@Getter
public class JsonLearnerRecordEventBuilder extends BaseJsonBuilder {

    private final String learnerId;
    private final String resourceId;

    public JsonLearnerRecordEventBuilder(String learnerId, String resourceId) {
        this.learnerId = learnerId;
        this.resourceId = resourceId;
    }

    public static JsonLearnerRecordEventBuilder create(String learnerId, String resourceId, String eventTimestamp) {
        JsonLearnerRecordEventBuilder builder = new JsonLearnerRecordEventBuilder(learnerId, resourceId);
        builder.root.put("resourceId", resourceId)
                .put("learnerId", learnerId)
                .put("eventTimestamp", eventTimestamp);
        return builder;
    }

}
