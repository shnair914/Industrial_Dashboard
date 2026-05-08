package com.dashboard.vacuum_distillation.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class OptimizationCandidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double refluxRatio;
    private double columnPressure;
    private double totalCost;
    private double totalEnergy;
    private double totalNumberOfStages;

    private boolean feasible;
    private boolean optimized;

    private String rejectionReason;

    @ManyToOne
    private OptimizationRun optimizationRun;


}
