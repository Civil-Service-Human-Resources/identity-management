package uk.gov.cshr.utils.stub;

import com.github.tomakehurst.wiremock.client.MappingBuilder;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.stubbing.StubMapping;
import org.springframework.stereotype.Service;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@Service
public class CslServiceStubService {

    public void getRequiredLearningForCourses(String dueDate, String response) {
        stubFor(
                WireMock.get(urlPathEqualTo("/csl_service/api/learning/required/courses"))
                        .withQueryParam("dueBy", equalTo(dueDate))
                        .withHeader("Authorization", equalTo("Bearer token"))
                        .willReturn(aResponse()
                                .withHeader("Content-Type", "application/json")
                                .withBody(response))
        );
    }

    public StubMapping queryLearnerRecordEvents(Integer page, String query, String response) {
        MappingBuilder mappingBuilder = WireMock.post(urlPathEqualTo("/csl_service/api/learner-record-events/query"))
                .withQueryParam("size", equalTo("200"))
                .withQueryParam("page", equalTo(page.toString()))
                .withRequestBody(equalToJson(query, true, true));

        return stubFor(
                mappingBuilder
                        .withHeader("Authorization", equalTo("Bearer token"))
                        .willReturn(aResponse()
                                .withHeader("Content-Type", "application/json")
                                .withBody(response))
        );
    }

}
