package com.dashboard.vacuum_distillation.repository;

import com.dashboard.vacuum_distillation.model.SimulationRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SimulationRunRepository extends JpaRepository<SimulationRun, Long> {

}
