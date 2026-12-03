package uk.gov.cshr.notifications.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import uk.gov.cshr.identity.entity.Identity;
import uk.gov.cshr.identity.entity.Reactivation;
import uk.gov.cshr.notifications.dto.MessageDto;
import uk.gov.cshr.notifications.dto.factory.MessageDtoFactory;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Service
public class MessageService {

    private final MessageDtoFactory messageDtoFactory;

    private final String suspensionMessageTemplateName;

    private final String deletionMessageTemplateName;

    private final String deletedMessageTemplateName;

    private final String reactivationTemplateName;

    private final String requiredLearningTemplateName;

    private final String resetUrl;

    private final String reactivationUrl;

    public MessageService(@Value("${govNotify.templateName.accountSuspension}") String suspensionMessageTemplateName,
                          @Value("${govNotify.templateName.accountDeletion}") String deletionMessageTemplateName,
                          @Value("${govNotify.templateName.accountDeleted}") String deletedMessageTemplateName,
                          @Value("${govNotify.templateName.reactivation}") String reactivationTemplateName,
                          @Value("${govNotify.templateName.requiredLearningReminder}") String requiredLearningTemplateName,
                          @Value("${identity.reset-uri}") String resetUrl,
                          @Value("${identity.reactivation-url}") String reactivationUrl,
                          MessageDtoFactory messageDtoFactory
    ) {
        this.messageDtoFactory = messageDtoFactory;
        this.suspensionMessageTemplateName = suspensionMessageTemplateName;
        this.deletionMessageTemplateName = deletionMessageTemplateName;
        this.deletedMessageTemplateName = deletedMessageTemplateName;
        this.reactivationTemplateName = reactivationTemplateName;
        this.requiredLearningTemplateName = requiredLearningTemplateName;
        this.resetUrl = resetUrl;
        this.reactivationUrl = reactivationUrl;
    }

    public MessageDto createSuspensionMessage(Identity identity) {
        Map<String, String> map = new HashMap<>();

        map.put("learnerName", identity.getEmail());
        map.put("resetUrl", resetUrl);

        return messageDtoFactory.create(identity.getEmail(), suspensionMessageTemplateName, map);
    }

    public MessageDto createDeletionMessage(Identity identity) {
        Map<String, String> map = new HashMap<>();

        map.put("learnerName", identity.getEmail());
        map.put("resetUrl", resetUrl);

        return messageDtoFactory.create(identity.getEmail(), deletionMessageTemplateName, map);
    }

    public MessageDto createDeletedMessage(Identity identity) {
        Map<String, String> map = new HashMap<>();

        map.put("learnerName", identity.getEmail());

        return messageDtoFactory.create(identity.getEmail(), deletedMessageTemplateName, map);
    }

    public MessageDto createReactivationMessage(Identity identity, Reactivation reactivation) {
        Map<String, String> map = new HashMap<>();

        map.put("learnerName", identity.getEmail());
        map.put("reactivationUrl", String.format(reactivationUrl, reactivation.getCode()));

        return messageDtoFactory.create(identity.getEmail(), reactivationTemplateName, map);
    }

    public MessageDto createRequiredLearningDueMessage(Integer deadlineDays, Collection<String> courseTitles, String email) {
        Map<String, Object> personalisation = new HashMap<>();
        personalisation.put("periodPermission", String.format("%s days", deadlineDays));
        personalisation.put("requiredLearning", courseTitles);
        personalisation.put("email address", email);
        return messageDtoFactory.create(email, requiredLearningTemplateName, personalisation);
    }

}
