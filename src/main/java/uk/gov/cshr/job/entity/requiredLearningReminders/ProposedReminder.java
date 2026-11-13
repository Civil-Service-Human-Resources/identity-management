package uk.gov.cshr.job.entity.requiredLearningReminders;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;
import java.util.Map;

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

    @Transient
    Map<Integer, Collection<String>> deadlineMap;

    public ProposedReminder(ReminderOrganisation reminderOrganisation, String userUid) {
        this.reminderOrganisation = reminderOrganisation;
        this.userUid = userUid;
    }
}
