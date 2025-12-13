package com.signalstack.orchestrator.job;

import com.signalstack.orchestrator.job.dto.JobResponse;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobController {
    private final JobRepository jobRepository;

    public JobController(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public JobResponse getJob(@PathVariable Long id) {
        Job job = jobRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Job not found"));
        return toResponse(job);
    }

    @GetMapping("/experiment/{experimentId}")
    @Transactional(readOnly = true)
    public List<JobResponse> getJobsByExperiment(@PathVariable Long experimentId) {
        List<Job> jobs = jobRepository.findByExperimentId(experimentId);
        return jobs.stream()
            .map(this::toResponse)
            .toList();
    }

    private JobResponse toResponse(Job job) {
        return new JobResponse(
            job.getId(),
            job.getExperiment().getId(),
            job.getStatus(),
            job.getSymbol(),
            job.getTimeframe(),
            job.getStart(),
            job.getStrategyId(),
            job.getParamsJson(),
            job.getLastError(),
            job.getCagr(),
            job.getMaxDrawdown(),
            job.getProfitFactor(),
            job.getFinalEquity(),
            job.getTradeCount(),
            job.getCreatedAt(),
            job.getUpdatedAt(),
            job.getStartedAt(),
            job.getFinishedAt()
        );
    }
}

