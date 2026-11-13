package uk.gov.cshr.job.entity.requiredLearningReminders;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uk.gov.cshr.job.entity.JobExecution;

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

    @OneToMany(mappedBy = "reminderOrganisation", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Collection<ProposedReminder> proposedReminders = new ArrayList<>();

    @OneToMany(mappedBy = "organisation", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Collection<ReminderMandatedLearning> mandatedLearning = new ArrayList<>();

    public ReminderOrganisation(JobExecution jobExecution, Integer organisationId) {
        this.jobExecution = jobExecution;
        this.organisationId = organisationId;
    }

    public Collection<String> getUserUids() {
        return proposedReminders.stream().map(ProposedReminder::getUserUid).toList();
    }

    public Collection<ReminderCourse> getCourses() {
        return mandatedLearning.stream().map(ReminderMandatedLearning::getCourse).toList();
    }

    public Map<String, ReminderCourse> getCoursesAsMap() {
        return getCourses().stream()
                .collect(Collectors.toMap(ReminderCourse::getCourseId, reminderCourse -> reminderCourse));
    }

}
