package com.signalstack.orchestrator.job;

import com.signalstack.orchestrator.experiment.Experiment;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;


@Entity
@Table(name="jobs")
@Getter
@Setter
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "experiment_id", nullable = false)
    private Experiment experiment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobStatus status = JobStatus.PENDING;
    

    @Column(nullable = false)
    private String symbol;

    @Column(nullable = false)
    private String timeframe;

    @Column(nullable = false)
    private Instant start;

    @Column(nullable = false)
    private String strategyId;

    @Lob
    @Column(nullable = false)
    private String paramsJson;

    private String lastError;

    private Double cagr;
    private Double maxDrawdown;
    private Double profitFactor;
    private Double finalEquity;
    private Integer tradeCount;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    private Instant startedAt;
    private Instant finishedAt;

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

}
