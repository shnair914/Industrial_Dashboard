package com.dashboard.vacuum_distillation.service;

import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import org.springframework.stereotype.Service;

@Service
public class EnergyService {
    private final MassBalanceService massService;
    private final ThermodynamicService thermService;

    public EnergyService(MassBalanceService massService, ThermodynamicService thermService){
        this.massService = massService;
        this.thermService = thermService;
    }


    public double calculateVaporFlowRate(SimulationRequestDTO request)
    {
        return massService.calculateDistillateFlowLK_NBA(request) + massService.calculateDistillateFlowHK_Five_CB(request)
                * (request.getRefluxRatio() + 1);
    }

    public double calculateReboilerDuty(SimulationRequestDTO request){
        return thermService.calculateOverallLatentHeat(request) * calculateVaporFlowRate(request);
    }

//    Assume total condenser duty equals boiler duty.
    public double totalEnergy(SimulationRequestDTO request){
        return calculateReboilerDuty(request) * 2;
    }


}
