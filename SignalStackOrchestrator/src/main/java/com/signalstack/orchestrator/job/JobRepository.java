package com.signalstack.orchestrator.job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;


public interface JobRepository extends JpaRepository<Job, Long> {
    Optional<Job> findTopyByStatusOrderByCreatedAtAsc(JobStatus status);
    List<Job> findByExperimentId(Long experimentId);
    long countByExperimentIdAndStatusIn(Long experimentId, Collection<JobStatus> statuses);
} 