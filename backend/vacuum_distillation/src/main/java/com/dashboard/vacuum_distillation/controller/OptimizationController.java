package com.dashboard.vacuum_distillation.controller;

import com.dashboard.vacuum_distillation.dto.OptimizationResponseDTO;
import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import com.dashboard.vacuum_distillation.dto.SimulationResponseDTO;
import com.dashboard.vacuum_distillation.mapper.OptimizationWrapper;
import com.dashboard.vacuum_distillation.model.OptimizationCandidate;
import com.dashboard.vacuum_distillation.model.OptimizationRun;
import com.dashboard.vacuum_distillation.repository.OptimizationCandidateRepository;
import com.dashboard.vacuum_distillation.repository.OptimizationRunRepository;
import com.dashboard.vacuum_distillation.service.OptimizationAsyncService;
import com.dashboard.vacuum_distillation.service.OptimizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/optimization")
public class OptimizationController {

    private final OptimizationService optimizationService;
    private final OptimizationAsyncService optimizationAsyncService;


    public OptimizationController(OptimizationService optimizationService,
                                  OptimizationAsyncService optimizationAsyncService
                                 ){
        this.optimizationService  = optimizationService;
        this.optimizationAsyncService = optimizationAsyncService;
    }

    @GetMapping("/optimization/{runId}")
    public OptimizationResponseDTO getOptimization(@PathVariable Long runId, @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue= "20") int size, @RequestParam(defaultValue = "false") boolean feasibleOnly){

        return optimizationService.getOptimizationResponse(
                runId,
                page,
                size,
                feasibleOnly
        );
    }

    @PostMapping("/optimize-async")
    public Map<String, Long> startOptimization(@RequestBody SimulationRequestDTO request, SimulationResponseDTO response){

        OptimizationRun run = optimizationService.createRun();

        optimizationAsyncService.runOptimizationAsync(run.getId(), request, response);

        return Map.of("runId", run.getId());
    }

    @PostMapping("/optimize")
    public ResponseEntity<Map<String, Long>> optimize(
            @RequestBody SimulationRequestDTO request, SimulationResponseDTO response
    ) throws ExecutionException, InterruptedException {

        OptimizationRun run = optimizationService.optimizeTotalCost(request, response);

        // 🔥 Return only runId
        return ResponseEntity.ok(
                Map.of("runId", run.getId())
        );
    }
}
