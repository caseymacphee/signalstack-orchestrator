package com.signalstack.orchestrator.experiment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateExperimentRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String strategyKey;

    @NotNull
    private String configJson;
}
