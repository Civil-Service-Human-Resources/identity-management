package uk.gov.cshr.job.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "job_notifications")
public class JobNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private JobExecution jobExecution;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private JobNotificationType notificationType;

    @Column(nullable = false)
    private LocalDateTime sentTimestamp;

    @Column(nullable = false, length = 50)
    private String userId;

    public JobNotification(JobExecution jobExecution, JobNotificationType notificationType, LocalDateTime sentTimestamp, String userId) {
        this.jobExecution = jobExecution;
        this.notificationType = notificationType;
        this.sentTimestamp = sentTimestamp;
        this.userId = userId;
    }
}
