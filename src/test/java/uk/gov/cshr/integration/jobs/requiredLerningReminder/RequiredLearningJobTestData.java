package uk.gov.cshr.integration.jobs.requiredLerningReminder;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.gov.cshr.utils.data.ArrayJsonContentBuilder;
import uk.gov.cshr.utils.data.learnerRecord.JsonLearnerRecordEventBuilder;
import uk.gov.cshr.utils.stub.StubService;

@Service
public class RequiredLearningJobTestData {

    @Autowired
    private StubService stubService;

    public void generateStubs() {
        stubService.getIdentityServiceStubService().getClientToken();
        stubService.getCslServiceStubService().getRequiredLearningForCourses("2023-01-02", "{}");
        stubService.getCslServiceStubService().getRequiredLearningForCourses("2023-01-15", "{}");
        stubService.getCslServiceStubService().getRequiredLearningForCourses("2023-01-31", """
                {
                    "course1": {
                        "title": "course 1",
                        "learningPeriods": {
                            "aud1": {
                                "learningPeriodStartTimestamp": "2022-01-01T00:00:00",
                                "learningPeriodEnd": "2023-01-31",
                                "organisationIds": [3, 4]
                            },
                            "aud2": {
                                "learningPeriodStartTimestamp": "2021-01-01T00:00:00",
                                "learningPeriodEnd": "2023-01-31",
                                "organisationIds": [5]
                            }
                        }
                    },
                    "course2": {
                        "title": "course 2",
                        "learningPeriods": {
                            "aud2": {
                                "learningPeriodStartTimestamp": "2022-01-01T00:00:00",
                                "learningPeriodEnd": "2023-01-31",
                                "organisationIds": [3, 4, 5]
                            }
                        }
                    }
                }
                """);
        stubService.getCsrsStubService().getRequiredLearningForCourses(3, 0, """
                {
                    "content": [
                        "uid1",
                        "uid2",
                        "uid3",
                        "uid4",
                        "uid5",
                        "uid6"
                    ],
                    "totalPages": 1
                }
                """);
        String learnerRecordEventResponse = ArrayJsonContentBuilder.create(
                JsonLearnerRecordEventBuilder.create("uid1", "course1", "2021-01-01T00:00:00"),
                JsonLearnerRecordEventBuilder.create("uid2", "course1", "2023-01-01T00:00:00"),
                JsonLearnerRecordEventBuilder.create("uid2", "course2", "2023-01-01T00:00:00"),
                JsonLearnerRecordEventBuilder.create("uid4", "course2", "2023-01-01T00:00:00")
        ).getAsPaginatedAndBuild(0, 200, 1);
        stubService.getCslServiceStubService().queryLearnerRecordEvents(0, """
                {
                    "userIds": [
                        "uid1",
                        "uid2",
                        "uid3",
                        "uid4",
                        "uid5",
                        "uid6"
                    ],
                    "resourceIds": [
                        "course1",
                        "course2"
                    ],
                    "after": "2022-01-01T00:00:00",
                    "eventTypes" : [ "COMPLETE_COURSE" ]
                }
                """, learnerRecordEventResponse);
        stubService.getNotificationServiceStubService().sendBulkEmails("""
                {
                    "emails": [
                        {
                            "name": "REQUIRED_LEARNING_DUE",
                            "personalisation": {
                                "periodPermission": "30 days",
                                "requiredLearning": ["course 2", "course 1"]
                            },
                            "recipient": "uid6@email.com"
                        }
                    ]
                }
                """, """
                {
                    "successfulEmailRefs": ["uid1"],
                    "failedEmails": []
                }
                """);
        stubService.getNotificationServiceStubService().sendBulkEmails("""
                {
                  "emails" : [ {
                    "name" : "REQUIRED_LEARNING_DUE",
                    "personalisation" : {
                      "periodPermission" : "30 days",
                      "requiredLearning" : [ "course 1" ]
                    },
                    "recipient" : "uid4@email.com"
                  } ]
                }
                """, """
                {
                    "successfulEmailRefs": ["uid4"],
                    "failedEmails": []
                }
                """);
        stubService.getNotificationServiceStubService().sendBulkEmails("""
                {
                  "emails" : [ {
                    "personalisation" : {
                      "periodPermission" : "30 days",
                      "requiredLearning" : [ "course 2", "course 1" ]
                    },
                    "recipient" : "uid5@email.com",
                    "name" : "REQUIRED_LEARNING_DUE"
                  } ]
                }
                """, """
                {
                    "successfulEmailRefs": ["uid5"],
                    "failedEmails": []
                }
                """);
        stubService.getNotificationServiceStubService().sendBulkEmails("""
                {
                  "emails" : [ {
                    "personalisation" : {
                      "periodPermission" : "30 days",
                      "requiredLearning" : [ "course 2", "course 1" ]
                    },
                    "recipient" : "uid3@email.com",
                    "name" : "REQUIRED_LEARNING_DUE"
                  } ]
                }
                """, """
                {
                    "successfulEmailRefs": ["uid3"],
                    "failedEmails": []
                }
                """);
        stubService.getNotificationServiceStubService().sendBulkEmails("""
                {
                  "emails" : [ {
                    "personalisation" : {
                      "periodPermission" : "30 days",
                      "requiredLearning" : [ "course 2", "course 1" ]
                    },
                    "recipient" : "uid1@email.com",
                    "name" : "REQUIRED_LEARNING_DUE"
                  } ]
                }
                """, """
                {
                    "successfulEmailRefs": ["uid1"],
                    "failedEmails": []
                }
                """);
    }
}
