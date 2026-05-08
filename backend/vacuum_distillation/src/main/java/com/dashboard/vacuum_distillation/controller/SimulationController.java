package com.dashboard.vacuum_distillation.controller;

import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import com.dashboard.vacuum_distillation.dto.SimulationResponseDTO;
import com.dashboard.vacuum_distillation.dto.SimulationRunDTO;
import com.dashboard.vacuum_distillation.service.SimulationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SimulationController {
    private final SimulationService simulationService;

    public SimulationController(SimulationService simulationService){
        this.simulationService = simulationService;
    }

    @PostMapping("/run")
    public ResponseEntity<SimulationRunDTO> runSimulation(@RequestBody @Valid SimulationRequestDTO request,
                                                          @RequestParam String simulationName){
       return ResponseEntity.ok(simulationService.runSimulation(request, simulationName));
    }
}
