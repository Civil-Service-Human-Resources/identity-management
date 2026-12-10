package uk.gov.cshr.service.jobs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uk.gov.cshr.domain.jobs.JobStatusType;
import uk.gov.cshr.domain.jobs.JobType;
import uk.gov.cshr.job.entity.Job;
import uk.gov.cshr.job.entity.JobExecution;
import uk.gov.cshr.job.entity.JobStatus;
import uk.gov.cshr.job.repository.JobExecutionRepository;
import uk.gov.cshr.job.repository.JobRepository;
import uk.gov.cshr.job.repository.JobStatusRepository;
import uk.gov.cshr.utils.IUtilService;

import static uk.gov.cshr.domain.jobs.JobStatusType.IN_PROGRESS;

@Service
@Slf4j
public class JobService {

    private final IUtilService utilService;
    private final JobRepository jobRepository;
    private final JobStatusRepository jobStatusRepository;
    private final JobExecutionRepository jobExecutionRepository;

    public JobService(IUtilService utilService, JobRepository jobRepository, JobStatusRepository jobStatusRepository, JobExecutionRepository jobExecutionRepository) {
        this.utilService = utilService;
        this.jobRepository = jobRepository;
        this.jobStatusRepository = jobStatusRepository;
        this.jobExecutionRepository = jobExecutionRepository;
    }

    public JobExecution createJob(JobType jobType) {
        log.info("Creating in-progress job {}", jobType.name());
        Job job = jobRepository.findByJobType(jobType);
        JobStatus jobStatus = jobStatusRepository.findByJobStatusType(IN_PROGRESS);
        JobExecution jobExecution = new JobExecution(job, jobStatus, utilService.getNowDateTime());
        jobExecutionRepository.save(jobExecution);
        return jobExecution;
    }

    public void endJob(JobExecution job, JobStatusType statusType) {
        log.info("Setting job {} to status {}", job.getJob().getJobName(), statusType.name());
        job.setEndTimestamp(utilService.getNowDateTime());
        job.setJobStatus(jobStatusRepository.findByJobStatusType(statusType));
        jobExecutionRepository.save(job);
    }

    public void deleteJob(JobExecution jobExecution) {
        log.info("Deleting job {}", jobExecution.getJob().getJobName());
        jobExecutionRepository.delete(jobExecution);
    }
}
