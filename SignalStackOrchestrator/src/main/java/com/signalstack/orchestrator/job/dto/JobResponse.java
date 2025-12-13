package com.signalstack.orchestrator.job.dto;

import com.signalstack.orchestrator.job.JobStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class JobResponse {
    private Long id;
    private Long experimentId;
    private JobStatus status;
    private String symbol;
    private String timeframe;
    private Instant start;
    private String strategyId;
    private String paramsJson;
    private String lastError;
    private Double cagr;
    private Double maxDrawdown;
    private Double profitFactor;
    private Double finalEquity;
    private Integer tradeCount;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant startedAt;
    private Instant finishedAt;
}

