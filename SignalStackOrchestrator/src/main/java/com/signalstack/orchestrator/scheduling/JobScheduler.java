package com.signalstack.orchestrator.scheduling;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import com.signalstack.orchestrator.job.JobService;

@Component
public class JobScheduler {

    private static final Logger logger = LoggerFactory.getLogger(JobScheduler.class);
    private final JobService jobService;

    public JobScheduler(JobService jobService) {
        this.jobService = jobService;
    }

    @Scheduled(fixedDelayString = "2000")
    public void dispatchJobs() {
        logger.info("Job scheduelr tick: checking for pending jobs");
        // Initial naive approach - run job every 2 seconds
        int processed = jobService.runNextPendingJob();
        logger.info("Job scheduler tick: {} jobs dispatched", processed);
    }
}
