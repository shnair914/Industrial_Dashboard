package com.dashboard.vacuum_distillation.service;

import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import org.springframework.stereotype.Service;

@Service
public class CostService {
    private final FUGService fug;
    private final ThermodynamicService thermService;

    public CostService(FUGService fug, ThermodynamicService thermService){
        this.fug = fug;
        this.thermService = thermService;
    }

//    Assume 5 year payback period, cost is over 1 year
    public double annualizedInstallationCost(SimulationRequestDTO request) {
        double feedFlowRate = request.getFeedFlowRate();
        double annualized_cost = 25000 * Math.pow(feedFlowRate / 100, 0.6) * Math.pow(fug.Gilliland(request), 0.8) * 1.2;
        return annualized_cost / 5;
    }

    public double operatingCost(SimulationRequestDTO request){
        return 0.08 * request.getFeedFlowRate() * (request.getRefluxRatio() + 1) * (request.getFeedTemperature() - thermService.findBoilingTemperatureLKEqualsColumnPressure(request));
    }

    public double calculateTotalAnnualCost(SimulationRequestDTO request){
        return annualizedInstallationCost(request) + operatingCost(request);
    }
}
