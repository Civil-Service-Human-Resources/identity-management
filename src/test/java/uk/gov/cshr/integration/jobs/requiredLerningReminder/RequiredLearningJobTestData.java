package uk.gov.cshr.integration.jobs.requiredLerningReminder;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.gov.cshr.job.entity.JobExecution;
import uk.gov.cshr.job.entity.requiredLearningReminders.ProposedReminder;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderCourse;
import uk.gov.cshr.job.entity.requiredLearningReminders.ReminderOrganisation;
import uk.gov.cshr.utils.data.ArrayJsonContentBuilder;
import uk.gov.cshr.utils.data.learnerRecord.JsonLearnerRecordEventBuilder;
import uk.gov.cshr.utils.stub.StubService;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

@Service
public class RequiredLearningJobTestData {

    @Autowired
    private StubService stubService;


    public Collection<ReminderOrganisation> generateReminderOrganisations(JobExecution findCoursesJob) {
        ReminderCourse course1Aud1 = new ReminderCourse("course1", "course 1", LocalDateTime.of(2022, 1, 1, 0, 0, 0), 30);
        ReminderCourse course1Aud2 = new ReminderCourse("course1", "course 1", LocalDateTime.of(2021, 1, 1, 0, 0, 0), 30);
        ReminderCourse course2 = new ReminderCourse("course2", "course 2", LocalDateTime.of(2022, 1, 1, 0, 0, 0), 30);
        ReminderOrganisation org3 = new ReminderOrganisation(findCoursesJob, 3);
        org3.addCourse(course1Aud1);
        org3.addCourse(course2);
        ReminderOrganisation org4 = new ReminderOrganisation(findCoursesJob, 4);
        org4.addCourse(course1Aud1);
        org4.addCourse(course2);
        ReminderOrganisation org5 = new ReminderOrganisation(findCoursesJob, 5);
        org5.addCourse(course1Aud2);
        org5.addCourse(course2);
        return List.of(org3, org4, org5);
    }

    public Collection<ProposedReminder> generateProposedReminders(JobExecution findUsersJob, ReminderOrganisation reminderOrganisation) {
        Collection<ProposedReminder> proposedReminders = Stream.of("uid1", "uid2", "uid3", "uid4", "uid5", "uid6").map(uid -> new ProposedReminder(reminderOrganisation, uid)).toList();
        reminderOrganisation.getProposedReminders().addAll(proposedReminders);
        reminderOrganisation.setProcessedJobExecution(findUsersJob);
        return proposedReminders;
    }

    public void generateGetMandatedLearningStubEmptyResponse() {
        stubService.getIdentityServiceStubService().getClientToken();
        stubService.getCslServiceStubService().getRequiredLearningForCourses("2023-01-02", "{}");
        stubService.getCslServiceStubService().getRequiredLearningForCourses("2023-01-15", "{}");
        stubService.getCslServiceStubService().getRequiredLearningForCourses("2023-01-31", "{}");
    }

    public void generateGetMandatedLearningStub() {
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
    }

    public void generateGetCivilServantUidsStub() {
        stubService.getIdentityServiceStubService().getClientToken();
        stubService.getCsrsStubService().getCivilServantUids(3, 0, """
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
    }

    public void generateGetLearnerRecordEventStubs() {
        stubService.getIdentityServiceStubService().getClientToken();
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
    }

    public void generateNotificationStubs() {
        stubService.getIdentityServiceStubService().getClientToken();
        stubService.getNotificationServiceStubService().sendBulkEmails("""
                {
                    "emails": [
                        {
                            "name": "REQUIRED_LEARNING_DUE",
                            "personalisation": {
                                "periodPermission": "30 days",
                                "requiredLearning": ["course 2", "course 1"],
                                "email address": "uid6@email.com"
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
                      "requiredLearning" : [ "course 1" ],
                      "email address": "uid4@email.com"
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
                      "requiredLearning" : [ "course 2", "course 1" ],
                      "email address": "uid5@email.com"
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
                      "requiredLearning" : [ "course 2", "course 1" ],
                      "email address": "uid3@email.com"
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
                      "requiredLearning" : [ "course 2", "course 1" ],
                      "email address": "uid1@email.com"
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
