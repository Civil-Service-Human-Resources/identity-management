package uk.gov.cshr.service.jobs;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.cshr.domain.jobs.JobResult;
import uk.gov.cshr.domain.jobs.JobStatusType;
import uk.gov.cshr.domain.jobs.JobType;
import uk.gov.cshr.job.entity.JobExecution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobRunnerTest {

    @Mock
    private JobService jobService;

    @InjectMocks
    private JobRunner jobRunner;

    @Mock
    private Job job;

    @Mock
    private JobExecution jobExecution;

    @Mock
    private JobResult jobResult;

    @BeforeEach
    void setUp() {
        when(job.getJobType()).thenReturn(JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_COURSES);
        when(jobService.createJob(JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_COURSES)).thenReturn(jobExecution);
    }

    @Test
    void run_shouldSaveJob_whenActionWasTaken() {
        when(job.run(jobExecution)).thenReturn(jobResult);
        when(jobResult.actionTaken()).thenReturn(true);

        jobRunner.run(job);

        verify(jobService).createJob(JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_COURSES);
        verify(job).run(jobExecution);
        verify(jobService).endJob(jobExecution, JobStatusType.COMPLETED);
        verify(jobService, never()).deleteJob(any());
    }

    @Test
    void run_shouldDeleteJob_whenNoActionTakenAndShouldDeleteIsTrue() {
        when(job.run(jobExecution)).thenReturn(jobResult);
        when(jobResult.actionTaken()).thenReturn(false);
        when(job.shouldDeleteIfNoActionTaken()).thenReturn(true);

        jobRunner.run(job);

        verify(jobService).createJob(JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_COURSES);
        verify(job).run(jobExecution);
        verify(jobService).deleteJob(jobExecution);
        verify(jobService, never()).endJob(any(), any());
    }

    @Test
    void run_shouldSaveJob_whenNoActionTakenAndShouldDeleteIsFalse() {
        when(job.run(jobExecution)).thenReturn(jobResult);
        when(job.shouldDeleteIfNoActionTaken()).thenReturn(false);

        jobRunner.run(job);

        verify(jobService).createJob(JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_COURSES);
        verify(job).run(jobExecution);
        verify(jobService).endJob(jobExecution, JobStatusType.NO_ACTION);
        verify(jobService, never()).deleteJob(any());
    }

    @Test
    void run_shouldFailJobAndRethrow_whenJobThrowsException() {
        RuntimeException expectedException = new RuntimeException("Job execution failed");
        when(job.run(jobExecution)).thenThrow(expectedException);

        RuntimeException actualException = assertThrows(
                RuntimeException.class,
                () -> jobRunner.run(job)
        );

        assertEquals("Job execution failed", actualException.getMessage());
        verify(jobService).createJob(JobType.REQUIRED_LEARNING_NOTIFICATION_FIND_COURSES);
        verify(job).run(jobExecution);
        verify(jobService).endJob(jobExecution, JobStatusType.FAILED);
        verify(jobService, never()).deleteJob(any());
    }
}
