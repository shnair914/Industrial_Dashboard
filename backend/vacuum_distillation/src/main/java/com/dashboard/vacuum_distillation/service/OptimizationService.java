package com.dashboard.vacuum_distillation.service;

import com.dashboard.vacuum_distillation.dto.OptimizationResponseDTO;
import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import com.dashboard.vacuum_distillation.dto.SimulationResponseDTO;
import com.dashboard.vacuum_distillation.mapper.OptimizationWrapper;
import com.dashboard.vacuum_distillation.model.OptimizationCandidate;
import com.dashboard.vacuum_distillation.model.OptimizationRun;
import com.dashboard.vacuum_distillation.model.OptimizationStatus;
import com.dashboard.vacuum_distillation.repository.OptimizationCandidateRepository;
import com.dashboard.vacuum_distillation.repository.OptimizationRunRepository;
import com.dashboard.vacuum_distillation.repository.UserRepository;
import com.dashboard.vacuum_distillation.utiltities.ParallelGridSearch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;
import java.lang.Runnable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import com.dashboard.vacuum_distillation.model.AppUser;

@Service
public class OptimizationService {

    private final SimulationService simulationService;
    private final OptimizationRunRepository runRepository;
    private final OptimizationCandidateRepository candidateRepository;
    private final OptimizationWrapper optimizationWrapper;
    private final UserRepository userRepository;

    public OptimizationService(SimulationService simulationService, OptimizationRunRepository runRepository,
                               OptimizationCandidateRepository candidateRepository, OptimizationWrapper optimizationWrapper,
                               UserRepository userRepository){
        this.simulationService = simulationService;
        this.runRepository = runRepository;
        this.candidateRepository = candidateRepository;
        this.optimizationWrapper = optimizationWrapper;
        this.userRepository = userRepository;
    }

    private SimulationRequestDTO copyRequest(SimulationRequestDTO original){
        SimulationRequestDTO copy = new SimulationRequestDTO();

        copy.setRefluxRatio(original.getRefluxRatio());
        copy.setColumnPressure(original.getColumnPressure());
        copy.setFeedFlowRate(original.getFeedFlowRate());
        copy.setFeedCompositionLK(original.getFeedCompositionLK());
        copy.setFeedCompositionHK(original.getFeedCompositionHK());
        copy.setFeedComposition_seven_cb(original.getFeedComposition_seven_cb());
        copy.setFeedComposition_eight_ocb(original.getFeedComposition_eight_ocb());
        copy.setFeedComposition_five_ct(original.getFeedComposition_five_ct());
        copy.setFeedTemperature(original.getFeedTemperature());
        return copy;
    }

    private Boolean isFeasible(SimulationRequestDTO request, SimulationResponseDTO response){

        double minimumRecovery = request.getDistillateLKRecovery();

        if(response.getDistillateFlowRateLK() < minimumRecovery){
            return false;
        }

        if(request.getRefluxRatio() < response.getMinReflux()){
            return false;
        }

        return response.getNumberOfStages() <= 100;

    }

    private String getReasonForRejection(SimulationRequestDTO request, SimulationResponseDTO response){
        if(request.getRefluxRatio() <= response.getMinReflux()){
            return "The reflux is below the minimum";
        }

        double minimumRecovery = request.getDistillateLKRecovery();

        if(response.getDistillateFlowRateLK() < minimumRecovery){
            return "The distillate recovery does not meet specification";
        }

        if(response.getNumberOfStages() > 100){
            return "Too many stages required for separation";
        }

        return null;
    }

    private OptimizationCandidate runGridSearch(SimulationRequestDTO baseRequest,
                                                OptimizationRun run,
                                                double pressureMin,
                                                double pressureMax,
                                                double pressureStep,
                                                double refluxMin,
                                                double refluxMax,
                                                double refluxStep) throws ExecutionException, InterruptedException {


        List<Double> pressures = generateRange(pressureMin, pressureMax, pressureStep);
        List<Double> refluxes = generateRange(refluxMin, refluxMax, refluxStep);

        int totalTasks = pressures.size() * refluxes.size();
        run.setTotalTasks(totalTasks);
        run.setCompletedTasks(0);
        run.setProgress(0);

        runRepository.save(run);

        AtomicInteger completedCounter = new AtomicInteger(0);

        Runnable progressCallBack = () -> {
            int completed = completedCounter.incrementAndGet();

            int percent = (int) ((completed * 100.0) / totalTasks);

            run.setCompletedTasks(completed);
            run.setProgress(percent);
            if(completed % 20 == 0 || completed == totalTasks){
                runRepository.save(run);
            }

        };

        List<OptimizationCandidate> candidates = ParallelGridSearch.execute(
                pressures,
                refluxes,
                (pressure, reflux) -> {
                   SimulationRequestDTO request = copyRequest(baseRequest);
                   request.setColumnPressure(pressure);
                   request.setRefluxRatio(reflux);

                   SimulationResponseDTO response = simulationService.calculateSimulation(request);

                   OptimizationCandidate candidate = new OptimizationCandidate();

                   candidate.setColumnPressure(pressure);
                   candidate.setRefluxRatio(reflux);
                   candidate.setOptimizationRun(run);
                   candidate.setTotalEnergy(response.getTotalEnergy());
                   candidate.setTotalCost(response.getTotalCost());
                   candidate.setTotalNumberOfStages(response.getNumberOfStages());
                   boolean feasible = isFeasible(request, response);
                   candidate.setFeasible(feasible);
                   candidate.setRejectionReason(feasible? null : getReasonForRejection(request, response));

                   return candidate;
                }, progressCallBack );
        OptimizationCandidate bestCandidate = candidates.stream()
                        .filter(OptimizationCandidate::isFeasible)
                                .min(Comparator.comparing(OptimizationCandidate::getTotalCost))
                                        .orElse(null);

        candidateRepository.saveAll(candidates);

        if(bestCandidate == null){
            throw new RuntimeException("No feasible optimization solution exists");
        }

        bestCandidate.setOptimized(true);
        candidateRepository.save(bestCandidate);
        return bestCandidate;

    }

    private List<Double> generateRange(double start, double end, double step){
        List<Double> values = new ArrayList<>();

        int steps = (int) ((end - start) / step + 1e-9);
        for(int i = 0; i <= steps; i++){
            values.add(start + (i + step));
        }
        return values;

    }

    public OptimizationRun optimizeTotalCost(SimulationRequestDTO baseRequest, SimulationResponseDTO response) throws ExecutionException, InterruptedException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assert authentication != null;
        String username = authentication.getName();

        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Username Already exists"));

        OptimizationRun run = new OptimizationRun();
        run.setUser(user);
        run.setOptimizationType("TAC_MINIMIZATION");
        run.setOptimizationFunction("MIN_TOTAL_COST");

        run = runRepository.save(run);

        OptimizationCandidate coarseBest = runGridSearch(baseRequest, run, 25, 100, 5,
                response.getMinReflux() * 1.2, baseRequest.getRefluxRatio() + 5, 0.5);

        OptimizationCandidate refinedBest = runGridSearch(baseRequest, run, Math.max(coarseBest.getColumnPressure() - 5, 25),
                Math.min(coarseBest.getColumnPressure() + 5, 100), 1, Math.max(coarseBest.getRefluxRatio() - 1, 1),
                Math.min(coarseBest.getRefluxRatio() + 1, 20), 0.1);

        refinedBest.setOptimized(true);
        candidateRepository.save(refinedBest);

        return run;
    }

    public OptimizationResponseDTO getOptimizationResponse(Long runId, int page, int size, boolean isFeasible) {

        OptimizationRun run = runRepository.findById(runId)
                .orElseThrow();

        Pageable pageable = PageRequest.of(page, size, Sort.by("totalCost").ascending());

        Page<OptimizationCandidate> candidatePage;

        if(isFeasible){
            candidatePage = candidateRepository.findByOptimizationRunIdAndFeasibleTrue(runId, pageable);
        }
        else{
            candidatePage = candidateRepository.findByOptimizationRunId(runId, pageable);
        }

        List<OptimizationCandidate> candidates = candidatePage.getContent();

        OptimizationCandidate best =
                candidateRepository.findByOptimizationRunIdAndOptimizedTrue(runId);


        OptimizationResponseDTO response =  optimizationWrapper.toResponseDTO(run, candidates, best);

        response.setCurrentPage(page);
        response.setPageSize(size);
        response.setTotalPages(candidatePage.getTotalPages());
        response.setTotalElements(candidatePage.getTotalElements());
        return response;
    }

    public OptimizationRun createRun(){
        OptimizationRun run  = new OptimizationRun();
        run.setStatus(OptimizationStatus.PENDING);
        run.setCreatedAt(LocalDateTime.now());

        return runRepository.save(run);
    }

    public void executeOptimization(OptimizationRun run, SimulationRequestDTO request, SimulationResponseDTO response) throws ExecutionException, InterruptedException {
        OptimizationCandidate best =
                runGridSearch(request,
                        run,
                        25,
                        100,
                        5,
                        response.getMinReflux() * 1.2,
                        request.getRefluxRatio() + 5,
                        0.1);
        best.setOptimized(true);
        candidateRepository.save(best);
    }
}
