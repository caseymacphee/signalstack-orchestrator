package com.signalstack.orchestrator.experiment;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "experiments")
@Getter
@Setter
public class Experiment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(nullable = false)
    private String strategyKey;

    @Lob
    @Column(nullable = false)
    private String configJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExperimentStatus status = ExperimentStatus.PENDING;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    private Integer totalJobs = 0;
    private Integer completedJobs = 0;

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
