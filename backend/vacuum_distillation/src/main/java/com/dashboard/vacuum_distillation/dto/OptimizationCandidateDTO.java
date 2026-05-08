package com.dashboard.vacuum_distillation.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OptimizationCandidateDTO {

    private double columnPressure;
    private double refluxRatio;

    private double totalCost;
    private double totalEnergy;
    private double numberOfStages;

    private boolean feasible;
    private boolean optimal;

    private String rejectionReason;
}
