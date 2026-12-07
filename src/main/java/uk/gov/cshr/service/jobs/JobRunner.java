package uk.gov.cshr.service.jobs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uk.gov.cshr.domain.jobs.JobResult;
import uk.gov.cshr.domain.jobs.JobStatusType;
import uk.gov.cshr.job.entity.JobExecution;

@Slf4j
@Service
public class JobRunner {

    private final JobService jobService;

    public JobRunner(JobService jobService) {
        this.jobService = jobService;
    }

    public void run(Job job) {
        log.info("Running job {}", job.getJobType());
        JobExecution jobExecution = jobService.createJob(job.getJobType());
        try {
            JobResult result = job.run(jobExecution);
            if (!result.actionTaken()) {
                log.info("No action taken");
                if (job.shouldDeleteIfNoActionTaken()) {
                    log.info("Job can be deleted, deleting job");
                    jobService.deleteJob(jobExecution);
                } else {
                    jobService.endJob(jobExecution, JobStatusType.NO_ACTION);
                }
            } else {
                jobService.endJob(jobExecution, JobStatusType.COMPLETED);
            }
        } catch (Exception e) {
            log.error("{} job failed: {}", job.getJobType(), String.valueOf(e));
            jobService.endJob(jobExecution, JobStatusType.FAILED);
            throw e;
        }
    }

}
