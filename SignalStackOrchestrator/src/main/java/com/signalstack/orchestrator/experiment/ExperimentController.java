package com.signalstack.orchestrator.experiment;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.signalstack.orchestrator.experiment.dto.ExperimentSummaryResponse;
import com.signalstack.orchestrator.experiment.dto.CreateExperimentRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;


@RestController
@RequestMapping("/api/v1/experiments")
public class ExperimentController {
    private final ExperimentService experimentService;


    public ExperimentController(ExperimentService experimentService) {
        this.experimentService = experimentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExperimentSummaryResponse createExperiment(@Valid @RequestBody CreateExperimentRequest request) {
        return experimentService.createExperiment(request);
    }

    @GetMapping("/{id}")
    public ExperimentSummaryResponse getExperiment(@PathVariable Long id) {
        return experimentService.getExpirement(id);
    }
}
