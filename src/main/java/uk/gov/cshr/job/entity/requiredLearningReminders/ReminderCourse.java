package uk.gov.cshr.job.entity.requiredLearningReminders;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

@Entity
@Table(name = "required_learning_reminder_courses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReminderCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToMany(mappedBy = "course", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Collection<ReminderMandatedLearning> mandatedLearning = new ArrayList<>();

    @Column(nullable = false, length = 50)
    private String courseId;

    @Column(nullable = false)
    private String courseTitle;

    @Column(nullable = false)
    private LocalDateTime learningPeriodStart;

    @Column(nullable = false)
    private Integer daysToDeadline;

    public ReminderCourse(String courseId, String courseTitle, LocalDateTime learningPeriodStart, Integer daysToDeadline) {
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.learningPeriodStart = learningPeriodStart;
        this.daysToDeadline = daysToDeadline;
    }
}
