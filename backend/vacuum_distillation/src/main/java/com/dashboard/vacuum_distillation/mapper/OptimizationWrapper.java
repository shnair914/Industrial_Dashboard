package com.dashboard.vacuum_distillation.mapper;

import com.dashboard.vacuum_distillation.dto.OptimizationCandidateDTO;
import com.dashboard.vacuum_distillation.dto.OptimizationResponseDTO;
import com.dashboard.vacuum_distillation.model.OptimizationCandidate;
import com.dashboard.vacuum_distillation.model.OptimizationRun;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OptimizationWrapper {

    public OptimizationCandidateDTO toCandidateDTO(OptimizationCandidate candidate){

        OptimizationCandidateDTO dto = new OptimizationCandidateDTO();
        dto.setColumnPressure(candidate.getColumnPressure());
        dto.setRefluxRatio(candidate.getRefluxRatio());

        dto.setTotalCost(candidate.getTotalCost());
        dto.setTotalEnergy(candidate.getTotalEnergy());
        dto.setNumberOfStages(candidate.getTotalNumberOfStages());

        dto.setFeasible(candidate.isFeasible());
        dto.setOptimal(candidate.isOptimized());
        dto.setRejectionReason(candidate.getRejectionReason());

        return dto;
    }

    public OptimizationResponseDTO toResponseDTO(OptimizationRun run, List<OptimizationCandidate> candidates,
                                                 OptimizationCandidate bestCandidate){
        OptimizationResponseDTO response =
                new OptimizationResponseDTO();

        response.setOptimizationRunId(run.getId());
        response.setOptimizationType(run.getOptimizationType());
        response.setObjectiveFunction(run.getOptimizationFunction());
        response.setProgress(run.getProgress());
        response.setStatus(run.getStatus().name());

        List<OptimizationCandidateDTO> candidateDTOs =
                candidates.stream()
                        .map(this::toCandidateDTO)
                        .toList();
        response.setCandidates(candidateDTOs);

        if (bestCandidate != null) {
            response.setBestCandidate(
                    toCandidateDTO(bestCandidate));
        }

        response.setTotalCandidates(candidateDTOs.size());

        response.setFeasibleCandidates(
                (int) candidates.stream()
                        .filter(OptimizationCandidate::isFeasible)
                        .count());

        response.setProgress(run.getProgress());
        response.setStatus(run.getStatus().name());

        return response;
    }
}
