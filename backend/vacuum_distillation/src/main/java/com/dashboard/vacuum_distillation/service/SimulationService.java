package com.dashboard.vacuum_distillation.service;

import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import com.dashboard.vacuum_distillation.dto.SimulationResponseDTO;
import com.dashboard.vacuum_distillation.dto.SimulationRunDTO;
import com.dashboard.vacuum_distillation.mapper.SimulationRunWrapper;
import com.dashboard.vacuum_distillation.model.SimulationRun;
import com.dashboard.vacuum_distillation.repository.SimulationRunRepository;
import org.springframework.stereotype.Service;

@Service
public class SimulationService {
        private final FUGService fugService;
        private final CostService costService;
        private final MassBalanceService massService;
        private final EnergyService energyService;
        private final SimulationRunRepository repository;
        private final SimulationRunWrapper mapper;

        public SimulationService(FUGService fugService, CostService costService,
                                 MassBalanceService massService, EnergyService energyService,
                                 SimulationRunRepository repository, SimulationRunWrapper mapper){
            this.fugService = fugService;
            this.costService = costService;
            this.massService = massService;
            this.energyService = energyService;
            this.repository = repository;
            this.mapper = mapper;
        }

    public SimulationRunDTO runSimulation(
            SimulationRequestDTO request,
            String simulationName) {

        SimulationResponseDTO response = calculateSimulation(request);

        SimulationRun savedRun = repository.save(
                mapper.toEntity(request, response, simulationName));

        return mapper.toDTO(savedRun);
    }

    public SimulationResponseDTO calculateSimulation(
            SimulationRequestDTO request) {

        SimulationResponseDTO response = new SimulationResponseDTO();

        response.setDistillateFlowRateHK(massService.vaporFractionHK(request));
        response.setDistillateFlowRateLK(massService.vaporFractionLK(request));
        response.setVaporFractionHK(massService.vaporFractionHK(request));
        response.setVaporFractionLK(massService.vaporFractionLK(request));
        response.setMinReflux(fugService.Underwood_Rmin(request));
        response.setMinNumberOfStages(fugService.Fensky_Nmin(request));
        response.setNumberOfStages(fugService.Gilliland(request));
        response.setInstallationCost(costService.annualizedInstallationCost(request));
        response.setOperatingCost(costService.operatingCost(request));
        response.setTotalCost(costService.calculateTotalAnnualCost(request));
        response.setReboilerDuty(energyService.calculateReboilerDuty(request));
        response.setTotalEnergy(energyService.totalEnergy(request));

        return response;
    }


}

