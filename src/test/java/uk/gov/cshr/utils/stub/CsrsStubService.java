package uk.gov.cshr.utils.stub;

import com.github.tomakehurst.wiremock.client.WireMock;
import org.springframework.stereotype.Service;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@Service
public class CsrsStubService {

    public void getRequiredLearningForCourses(Integer organisationId, Integer page, String response) {
        stubFor(
                WireMock.get(urlPathEqualTo("/csrs/civilServants"))
                        .withQueryParam("page", equalTo(page.toString()))
                        .withQueryParam("size", equalTo("200"))
                        .withQueryParam("organisationId", equalTo(organisationId.toString()))
                        .withHeader("Authorization", equalTo("Bearer token"))
                        .willReturn(aResponse()
                                .withHeader("Content-Type", "application/json")
                                .withBody(response))
        );
    }

}
