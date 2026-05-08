package com.dashboard.vacuum_distillation.service;

import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import org.springframework.stereotype.Service;

@Service
public class MassBalanceService {

    public double calculateDistillateFlowHK_Five_CB(SimulationRequestDTO request){
        return request.getFeedFlowRate() * request.getFeedCompositionHK() * (1 - request.getBottomsHKRecovery());
    }

    public double calculateDistillateFlowLK_NBA(SimulationRequestDTO request){
        return request.getFeedFlowRate() * request.getFeedCompositionLK() * (request.getDistillateLKRecovery());
    }

    public double calculateBottomsFlowsHK_Five_CB(SimulationRequestDTO request){
        return request.getFeedFlowRate() * request.getFeedCompositionHK() * (request.getBottomsHKRecovery());
    }

    public double calculateBottomsFlowsLK_NBA(SimulationRequestDTO request){
        return request.getFeedFlowRate() * request.getFeedCompositionLK()* (1 - request.getDistillateLKRecovery());
    }

    public double vaporFractionLK(SimulationRequestDTO request){
       return calculateDistillateFlowLK_NBA(request) / (calculateDistillateFlowLK_NBA(request) + calculateDistillateFlowHK_Five_CB(request));
    }

    public double vaporFractionHK(SimulationRequestDTO request){
        return calculateDistillateFlowHK_Five_CB(request) / (calculateDistillateFlowLK_NBA(request) + calculateDistillateFlowHK_Five_CB(request));
    }

}
