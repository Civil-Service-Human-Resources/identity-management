package uk.gov.cshr.notifications.dto.factory;

import org.springframework.stereotype.Component;
import uk.gov.cshr.notifications.dto.MessageDto;

import java.util.Map;

@Component
public class MessageDtoFactory {
    public MessageDto create(String recipient, String templateName, Map<String, ?> personalisation) {
        return new MessageDto(personalisation, recipient, templateName);
    }
}
