package com.dashboard.vacuum_distillation.dto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OptimizationResponseDTO {

    private Long optimizationRunId;
    private String optimizationType;
    private String objectiveFunction;

    private OptimizationCandidateDTO bestCandidate;

    private List<OptimizationCandidateDTO> candidates;

    private int totalCandidates;
    private int feasibleCandidates;

    private int progress;
    private String status;

    private int currentPage;
    private int pageSize;
    private int totalPages;
    private Long totalElements;
}

/*
* 
*
*
*
* */