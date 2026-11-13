package uk.gov.cshr.domain.jobs;

import lombok.Getter;

@Getter
public enum JobNotificationType {
    DEACTIVATE("DEACTIVATE"),
    DELETION_WARNING("DELETION_WARNING"),
    DELETE("DELETE"),
    REQUIRED_LEARNING_DUE("REQUIRED_LEARNING_DUE");

    private final String type;

    JobNotificationType(String type) {
        this.type = type;
    }
}
