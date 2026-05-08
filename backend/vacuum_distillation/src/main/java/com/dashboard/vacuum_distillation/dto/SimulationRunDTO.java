package com.dashboard.vacuum_distillation.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SimulationRunDTO {
    private Long id;
    private LocalDateTime createdAt;
    private String simulationName;

    private SimulationRequestDTO inputs;
    private SimulationResponseDTO outputs;
}
