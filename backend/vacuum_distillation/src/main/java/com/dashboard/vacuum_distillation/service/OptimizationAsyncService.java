package com.dashboard.vacuum_distillation.service;

import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import com.dashboard.vacuum_distillation.dto.SimulationResponseDTO;
import com.dashboard.vacuum_distillation.model.OptimizationRun;
import com.dashboard.vacuum_distillation.model.OptimizationStatus;
import com.dashboard.vacuum_distillation.repository.OptimizationRunRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;

@Service
public class OptimizationAsyncService {

    private final OptimizationService optimizationService;
    private final OptimizationRunRepository runRepository;

    public OptimizationAsyncService(OptimizationService optimizationService, OptimizationRunRepository runRepository){
        this.optimizationService = optimizationService;
        this.runRepository = runRepository;
    }

    @Async("optimzationExecutor")
    public void runOptimizationAsync(Long runId, SimulationRequestDTO request, SimulationResponseDTO response){

        OptimizationRun run = runRepository.findById(runId).orElseThrow();

        try{
            run.setStatus(OptimizationStatus.RUNNING);
            runRepository.save(run);

            optimizationService.executeOptimization(run, request, response);
        }
        catch(Exception e) {
            run.setStatus(OptimizationStatus.FAILED);
            run.setErrorMessage(e.getMessage());
        }

        runRepository.save(run);
    }
}
