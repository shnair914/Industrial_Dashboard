package com.dashboard.vacuum_distillation.repository;

import com.dashboard.vacuum_distillation.model.OptimizationRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OptimizationRunRepository extends JpaRepository<OptimizationRun, Long> {
    List<OptimizationRun> findBySimulationRun_Id(Long simulationId);
}
