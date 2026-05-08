package com.dashboard.vacuum_distillation.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "simulation_runs")
public class SimulationRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime createdAt = LocalDateTime.now();

    private String simulationName;

    // INPUTS
    private double refluxRatio;
    private double columnPressure;
    private double feedFlowRate;
    private double feedCompositionLK;
    private double feedCompositionHK;
    private double feedCompositionSevenCb;
    private double feedCompositionEightOcb;
    private double feedCompositionFiveCt;
    private double feedTemperature;

    // OUTPUTS
    private double distillateFlowRateHK;
    private double distillateFlowRateLK;
    private double vaporFractionHK;
    private double vaporFractionLK;
    private double minReflux;
    private int minNumberOfStages;
    private int numberOfStages;
    private double installationCost;
    private double operatingCost;
    private double totalCost;
    private double reboilerDuty;
    private double totalEnergy;

}
