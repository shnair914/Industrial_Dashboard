package com.dashboard.vacuum_distillation.service;

import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import org.springframework.stereotype.Service;
import java.lang.Math;

@Service
public class FUGService {
    private final MassBalanceService massService;
    private final ThermodynamicService thermService;
    public FUGService(MassBalanceService massService, ThermodynamicService thermService){
        this.massService = massService;
        this.thermService = thermService;
    }

    public int Fensky_Nmin(SimulationRequestDTO request){
        double numerator = Math.log10((massService.calculateDistillateFlowLK_NBA(request) / massService.calculateBottomsFlowsLK_NBA(request)) *
                (massService.calculateBottomsFlowsHK_Five_CB(request) / massService.calculateDistillateFlowHK_Five_CB(request)));
        double denominator = Math.log10(thermService.calculateRelativeVolatility_nBA(request) / thermService.calculateRelativeVolatility_five_CB());
        return (int) (numerator / denominator);
    }

    public double Underwood_Rmin(SimulationRequestDTO request) {
        double initial_guess = (thermService.calculateRelativeVolatility_nBA(request) + thermService.calculateRelativeVolatility_five_CB()) / 2;

        while (true) {
            double underwood_function = (thermService.calculateRelativeVolatility_nBA(request) * request.getFeedCompositionLK()) / (thermService.calculateRelativeVolatility_nBA(request) - initial_guess) +
                    (thermService.calculateRelativeVolatility_five_CB() * request.getFeedCompositionHK()) / (thermService.calculateRelativeVolatility_five_CB() - initial_guess) +
                    (thermService.calculateRelativeVolatility_seven_CB(request) * request.getFeedComposition_seven_cb()) / (thermService.calculateRelativeVolatility_seven_CB(request) - initial_guess) +
                    (thermService.calculateRelativeVolatility_eight_OCB(request) * request.getFeedComposition_eight_ocb()) / (thermService.calculateRelativeVolatility_eight_OCB(request) - initial_guess) +
                    (thermService.calculateRelativeVolatility_five_CT(request) * request.getFeedComposition_five_ct()) / (thermService.calculateRelativeVolatility_five_CT(request) - initial_guess) - 1;

            double underwood_function_derivative = (thermService.calculateRelativeVolatility_nBA(request) * request.getFeedCompositionLK()) / Math.pow((thermService.calculateRelativeVolatility_nBA(request) - initial_guess), 2) +
                    (thermService.calculateRelativeVolatility_five_CB() * request.getFeedCompositionHK()) / Math.pow((thermService.calculateRelativeVolatility_five_CB() - initial_guess), 2) +
                    (thermService.calculateRelativeVolatility_seven_CB(request) * request.getFeedComposition_seven_cb()) / Math.pow((thermService.calculateRelativeVolatility_seven_CB(request) - initial_guess), 2) +
                    (thermService.calculateRelativeVolatility_eight_OCB(request) * request.getFeedComposition_eight_ocb()) / Math.pow((thermService.calculateRelativeVolatility_eight_OCB(request) - initial_guess), 2) +
                    (thermService.calculateRelativeVolatility_five_CT(request) * request.getFeedComposition_five_ct()) / Math.pow((thermService.calculateRelativeVolatility_five_CT(request) - initial_guess), 2);
            double new_theta = initial_guess - (underwood_function / underwood_function_derivative);
            if (Math.abs(new_theta - initial_guess) < 1E-6) {
                initial_guess = new_theta;
                break;
            }
            initial_guess = new_theta;
        }

        double lk_Dist_Comp = massService.calculateDistillateFlowLK_NBA(request) / (massService.calculateDistillateFlowLK_NBA(request) + massService.calculateDistillateFlowHK_Five_CB(request));
        double hk_Dist_Comp = massService.calculateDistillateFlowHK_Five_CB(request) / (massService.calculateDistillateFlowLK_NBA(request) + massService.calculateDistillateFlowHK_Five_CB(request));


        return (thermService.calculateRelativeVolatility_nBA(request) * lk_Dist_Comp)
                / (thermService.calculateRelativeVolatility_nBA(request) - initial_guess)
                + (thermService.calculateRelativeVolatility_five_CB() * hk_Dist_Comp)
                / (thermService.calculateRelativeVolatility_five_CB() - initial_guess)
                - 1;

    }

    public int Gilliland( SimulationRequestDTO request){
        double Rmin = Underwood_Rmin(request);
        if(request.getRefluxRatio() <= Rmin){
            throw new IllegalArgumentException(
                    "Reflux ratio must exceed minimum reflux ratio (" + Rmin + ")"
            );
        }

        double X = (request.getRefluxRatio() - Rmin) / (request.getRefluxRatio() + 1);
        double Y = 0.75 * (1 - Math.pow(X, 0.566));
        double N =  (Y + Fensky_Nmin(request)) / (1 - Y);
        return (int) N;
    }

}
