package com.dashboard.vacuum_distillation.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class OptimizationRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private OptimizationStatus status;

    private String errorMessage;

    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    private String optimizationType;
    private String optimizationFunction;
//    Tracking
    private int totalTasks;
    private int completedTasks;
    private int progress;

    @ManyToOne
    private SimulationRun simulationRun;

    @ManyToOne
    private AppUser user;

}
