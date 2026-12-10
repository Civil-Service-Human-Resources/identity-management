package uk.gov.cshr.job.entity.requiredLearningReminders;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uk.gov.cshr.domain.jobs.requiredLearningReminders.ProposedNotificationMap;
import uk.gov.cshr.job.entity.JobExecution;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

@Entity
@Table(name = "required_learning_reminder_organisations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReminderOrganisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private JobExecution jobExecution;

    @Column(nullable = false)
    private Integer organisationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private JobExecution processedJobExecution;

    @OneToMany(mappedBy = "reminderOrganisation", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Collection<ProposedReminder> proposedReminders = new ArrayList<>();

    @OneToMany(mappedBy = "organisation", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Collection<ReminderMandatedLearning> mandatedLearning = new ArrayList<>();

    public ReminderOrganisation(JobExecution jobExecution, Integer organisationId) {
        this.jobExecution = jobExecution;
        this.organisationId = organisationId;
    }

    public void addCourse(ReminderCourse course) {
        getMandatedLearning().add(new ReminderMandatedLearning(this, course));
    }

    public Collection<String> getUserUids() {
        return proposedReminders.stream().map(ProposedReminder::getUserUid).toList();
    }

    public Collection<ReminderCourse> getCourses() {
        return mandatedLearning.stream().map(ReminderMandatedLearning::getCourse).toList();
    }

    public Collection<String> getCourseIds() {
        return getCourses().stream().map(ReminderCourse::getCourseId).toList();
    }

    public LocalDateTime getEarliestLearningPeriod() {
        return getCourses().stream().map(ReminderCourse::getLearningPeriodStart).min(LocalDateTime::compareTo).stream().findFirst()
                .orElse(LocalDateTime.of(2000, 1, 1, 0, 0));
    }

    public ProposedNotificationMap getNotificationMap(Integer userLimit) {
        Map<String, ProposedReminder> proposedReminders = getProposedReminders().stream().limit(userLimit)
                .collect(Collectors.toMap(ProposedReminder::getUserUid, p -> p));
        return new ProposedNotificationMap(proposedReminders, getCourses());
    }
}
