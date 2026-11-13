package uk.gov.cshr.notifications.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import uk.gov.cshr.client.notificationService.INotificationServiceClient;
import uk.gov.cshr.notifications.dto.BulkSendEmail;
import uk.gov.cshr.notifications.dto.BulkSendEmailResponse;
import uk.gov.cshr.notifications.dto.MessageDto;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static uk.gov.cshr.utils.Util.batchList;

@Service
@Slf4j
public class NotificationService {

    private final INotificationServiceClient client;
    private final Integer bulkBatchSize;

    public NotificationService(INotificationServiceClient client,
                               @Value("${notifications.bulkBatchSize}") Integer bulkBatchSize) {
        this.client = client;
        this.bulkBatchSize = bulkBatchSize;
    }

    public boolean send(MessageDto message) {
        return send(Collections.singletonList(message)).getSuccessfulEmailRefs().size() == 1;
    }

    public BulkSendEmailResponse send(Collection<MessageDto> messages) {
        BulkSendEmailResponse response = new BulkSendEmailResponse(new ArrayList<>(), new ArrayList<>());
        for (List<MessageDto> batch : batchList(new ArrayList<>(messages), bulkBatchSize)) {
            BulkSendEmail body = new BulkSendEmail(batch);
            BulkSendEmailResponse batchResponse = client.bulkSendEmails(body);
            response.getFailedEmails().addAll(batchResponse.getFailedEmails());
            response.getSuccessfulEmailRefs().addAll(batchResponse.getSuccessfulEmailRefs());
        }
        if (!response.getFailedEmails().isEmpty()) {
            response.getFailedEmails().forEach(failedEmail -> log.error("Email {} failed to send. Reason: {}", failedEmail.getResource(), failedEmail.getReason()));
        }
        return response;
    }
}
