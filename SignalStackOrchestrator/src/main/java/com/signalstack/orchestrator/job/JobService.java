package com.signalstack.orchestrator.job;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.signalstack.orchestrator.experiment.config.ExperimentConfig;

import com.signalstack.orchestrator.experiment.Experiment;
import com.signalstack.orchestrator.experiment.ExperimentRepository;
import com.signalstack.orchestrator.experiment.ExperimentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import signalstack.v1.Backtest.RunBacktestRequest;
import signalstack.v1.Backtest.RunBacktestResponse;
import signalstack.v1.Backtest.BacktestMetrics;
import signalstack.v1.BacktestServiceGrpc;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

import static com.signalstack.orchestrator.util.ParamMapper.parseParamsJson;
import static com.signalstack.orchestrator.util.ProtoTime.toProto;


@Service
public class JobService {
    private static final Logger logger = LoggerFactory.getLogger(JobService.class);
    
    private final JobRepository jobRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ExperimentRepository experimentRepository;
    private final BacktestServiceGrpc.BacktestServiceBlockingStub backtestStub;


    public JobService(JobRepository jobRepository, ExperimentRepository experimentRepository, BacktestServiceGrpc.BacktestServiceBlockingStub backtestStub) {
        this.jobRepository = jobRepository;
        this.experimentRepository = experimentRepository;
        this.backtestStub = backtestStub;
    }

    @Transactional
    public int runNextPendingJob() {
        Job job = jobRepository.findTopByStatusOrderByCreatedAtAsc(JobStatus.PENDING).orElse(null);
        if (job == null) {
            return 0;
        }
        job.setStatus(JobStatus.RUNNING);
        job.setStartedAt(Instant.now());
        jobRepository.save(job);
        
        logger.info("Processing job {} for experiment {}", job.getId(), job.getExperiment().getId());
        
        try {
            RunBacktestRequest request = toGrpcRequest(job);
            logger.debug("Sending gRPC request for job {}: symbol={}, timeframe={}, strategy={}", 
                job.getId(), job.getSymbol(), job.getTimeframe(), job.getStrategyId());
            
            RunBacktestResponse response = backtestStub.runBacktest(request);
            logger.info("Job {} completed successfully", job.getId());
            handleJobResult(job, response);
        } catch (Exception e) {
            logger.error("Job {} failed with error: {}", job.getId(), e.getMessage(), e);
            job.setStatus(JobStatus.FAILED);
            job.setLastError("GRPC Error: " + e.getMessage());
            job.setFinishedAt(Instant.now());
            jobRepository.save(job);
            updateExperimentStatus(job.getExperiment());
        }
        return 1;
    }

    private RunBacktestRequest toGrpcRequest(Job job) {
        var paramsMap = parseParamsJson(job.getParamsJson());

        RunBacktestRequest.Builder builder = RunBacktestRequest.newBuilder()
                .setJobId(job.getId().toString())
                .setSymbol(job.getSymbol())
                .setTimeframe(job.getTimeframe())
                .setStart(toProto(job.getStart()))
                .setStrategyId(job.getStrategyId());

        builder.putAllParams(paramsMap);

        return builder.build();
    }

    @Transactional
    protected void handleJobResult(Job job, RunBacktestResponse response) {
        BacktestMetrics metrics = response.getMetrics();

        job.setCagr(metrics.getCagr());
        job.setMaxDrawdown(metrics.getMaxDrawdown());
        job.setProfitFactor(metrics.getProfitFactor());
        job.setFinalEquity(metrics.getFinalEquity());
        job.setTradeCount(response.getTradesCount());

        job.setStatus(JobStatus.SUCCESS);
        job.setFinishedAt(Instant.now());
        job.setLastError(null);
        jobRepository.save(job);

        updateExperimentStatus(job.getExperiment());
    }

    private void updateExperimentStatus(Experiment experiment) {
        int completed = Math.toIntExact(jobRepository.countByExperimentIdAndStatusIn(
            experiment.getId(),
            List.of(JobStatus.SUCCESS, JobStatus.FAILED, JobStatus.CANCELLED)
        ));
        experiment.setCompletedJobs(completed);

        if (experiment.getTotalJobs() != null && experiment.getTotalJobs() == completed) {
            // simple rule - if any jobs failed mark as failed
            boolean anyFailed = jobRepository.countByExperimentIdAndStatusIn(
                experiment.getId(),
                List.of(JobStatus.FAILED)
            ) > 0;
            experiment.setStatus(anyFailed ? ExperimentStatus.FAILED : ExperimentStatus.COMPLETED);
        } else if (experiment.getStatus() == ExperimentStatus.PENDING) {
            experiment.setStatus(ExperimentStatus.RUNNING);
        }
        experimentRepository.save(experiment);
    }
@Transactional
public void createJobsForExperiment(Experiment experiment) {
    try {
        ExperimentConfig cfg = objectMapper.readValue(
                experiment.getConfigJson(),
                ExperimentConfig.class
        );

        // Validate required fields
        if (cfg.getSymbols() == null || cfg.getSymbols().isEmpty()) {
            throw new IllegalArgumentException("ExperimentConfig.symbols must not be empty");
        }
        if (cfg.getTimeframe() == null || cfg.getTimeframe().isBlank()) {
            throw new IllegalArgumentException("ExperimentConfig.timeframe is required");
        }
        if (cfg.getStartDate() == null || cfg.getStartDate().isBlank()) {
            throw new IllegalArgumentException("ExperimentConfig.startDate is required (format: YYYY-MM-DD)");
        }
        if (experiment.getStrategyKey() == null || experiment.getStrategyKey().isBlank()) {
            throw new IllegalArgumentException("Experiment.strategyKey is required");
        }

        LocalDate startDate = LocalDate.parse(cfg.getStartDate());
        Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();

        List<Job> jobs = new ArrayList<>();

        List<String> symbols = cfg.getSymbols();
        List<Map<String, String>> paramSets = cfg.getParams();

        if (paramSets == null || paramSets.isEmpty()) {
            // if you want, treat this as a single empty param set
            paramSets = List.of(Map.of());
        }

        for (String symbol : symbols) {
            for (Map<String, String> paramSet : paramSets) {
                Job job = new Job();
                job.setExperiment(experiment);
                job.setStatus(JobStatus.PENDING);
                job.setSymbol(symbol);
                job.setTimeframe(cfg.getTimeframe());
                job.setStart(startInstant);
                job.setStrategyId(experiment.getStrategyKey());

                // store just this param set as JSON
                String paramsJson = objectMapper.writeValueAsString(paramSet);
                job.setParamsJson(paramsJson);

                jobs.add(job);
            }
        }

        jobRepository.saveAll(jobs);

        experiment.setTotalJobs(jobs.size());
        experiment.setCompletedJobs(0);
        experimentRepository.save(experiment);

    } catch (Exception e) {
        throw new IllegalArgumentException(
                "Failed to parse experiment config or create jobs: " + e.getMessage(), e
        );
    }
}

}
