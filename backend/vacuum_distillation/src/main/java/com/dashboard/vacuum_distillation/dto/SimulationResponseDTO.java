package com.dashboard.vacuum_distillation.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SimulationResponseDTO {
    private int minNumberOfStages;
    private int numberOfStages;
    private double minReflux;
    private double installationCost;
    private double operatingCost;
    private double totalEnergy;
    private double reboilerDuty;
    private double totalCost;
    private double distillateFlowRateLK;
    private double distillateFlowRateHK;
    private double vaporFractionLK;
    private double vaporFractionHK;

}
