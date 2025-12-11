package com.signalstack.orchestrator.experiment.dto;

import com.signalstack.orchestrator.experiment.ExperimentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ExperimentSummaryResponse {

    private Long id;
    private String name;
    private String strategyKey;
    private ExperimentStatus status;
    private Integer totalJobs;
    private Integer completedJobs;
}
