package uk.gov.cshr.job.entity.requiredLearningReminders;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "required_learning_proposed_reminders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProposedReminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private ReminderOrganisation reminderOrganisation;

    @Column(nullable = false)
    private String userUid;

    public ProposedReminder(ReminderOrganisation reminderOrganisation, String userUid) {
        this.reminderOrganisation = reminderOrganisation;
        this.userUid = userUid;
    }
}
