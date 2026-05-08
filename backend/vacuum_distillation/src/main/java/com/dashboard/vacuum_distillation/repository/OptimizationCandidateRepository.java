package com.dashboard.vacuum_distillation.repository;

import com.dashboard.vacuum_distillation.model.OptimizationCandidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OptimizationCandidateRepository extends JpaRepository<OptimizationCandidate, Long> {

    Page<OptimizationCandidate> findByOptimizationRunId(Long optimizationRunId, Pageable pageable);

    Page<OptimizationCandidate> findByOptimizationRunIdAndFeasibleTrue(
            Long optimizationRunId, Pageable pageable);

    OptimizationCandidate findByOptimizationRunIdAndOptimizedTrue(Long runId);
}
