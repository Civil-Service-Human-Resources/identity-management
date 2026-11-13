package uk.gov.cshr.utils.stub;

import com.github.tomakehurst.wiremock.client.WireMock;
import org.springframework.stereotype.Service;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@Service
public class NotificationServiceStubService {

    public void sendBulkEmails(String expBody, String response) {
        stubFor(
                WireMock.post(urlPathEqualTo("/notification_service/notifications/emails/bulk/send"))
                        .withHeader("Authorization", equalTo("Bearer token"))
                        .withRequestBody(equalToJson(expBody, true, true))
                        .willReturn(aResponse()
                                .withHeader("Content-Type", "application/json")
                                .withBody(response))
        );
    }

}
