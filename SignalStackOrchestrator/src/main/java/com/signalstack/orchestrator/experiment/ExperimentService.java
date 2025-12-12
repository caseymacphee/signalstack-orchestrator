package com.signalstack.orchestrator.experiment;

import com.signalstack.orchestrator.experiment.dto.CreateExperimentRequest;
import com.signalstack.orchestrator.experiment.dto.ExperimentSummaryResponse;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.signalstack.orchestrator.job.JobService;



@Service
public class ExperimentService {
    private final ExperimentRepository experimentRepository;
    private final JobService jobService;


    public ExperimentService(ExperimentRepository experimentRepository, JobService jobService) {
        this.experimentRepository = experimentRepository;
        this.jobService = jobService;
    }

    @Transactional
    public ExperimentSummaryResponse createExperiment(CreateExperimentRequest request) {
        Experiment experiment = new Experiment();
        experiment.setName(request.getName());
        experiment.setStrategyKey(request.getStrategyKey());
        experiment.setConfigJson(request.getConfigJson());
        experiment.setStatus(ExperimentStatus.PENDING);
        Experiment saved = experimentRepository.save(experiment);
        jobService.createJobsForExperiment(saved);

        return toSummary(saved);
    }

    @Transactional(readOnly = true)
    public ExperimentSummaryResponse getExpirement(Long expirementId) {
        Experiment experiment = experimentRepository.findById(expirementId)
        .orElseThrow(() -> new EntityNotFoundException("Experiment not found"));
        return toSummary(experiment);

    }

    @Transactional
    public void updateProgresss(Experiment experiment, int completedJobs) {
        experiment.setCompletedJobs(completedJobs);
        experimentRepository.save(experiment);
    }

    private ExperimentSummaryResponse toSummary(Experiment experiment) {
        ExperimentSummaryResponse dto = new ExperimentSummaryResponse(
            experiment.getId(),
            experiment.getName(),
            experiment.getStrategyKey(),
            experiment.getStatus(),
            experiment.getTotalJobs(),
            experiment.getCompletedJobs()
        );
        return dto;
    }
}
