package uk.gov.cshr.job.entity.requiredLearningReminders;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "required_learning_reminder_mandated_learning")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReminderMandatedLearning {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "organisation_id")
    private ReminderOrganisation organisation;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "course_id")
    private ReminderCourse course;

    public ReminderMandatedLearning(ReminderOrganisation organisation, ReminderCourse course) {
        this.organisation = organisation;
        this.course = course;
    }
}
