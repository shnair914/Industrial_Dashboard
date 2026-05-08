package com.dashboard.vacuum_distillation.service;
import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import org.springframework.stereotype.Service;

@Service
public class ThermodynamicService {
    private final MassBalanceService massService;

    public ThermodynamicService(MassBalanceService massService){
        this.massService = massService;
    }

    public double calculatePsat(double AntoineA, double AntoineB, double AntoineC, double temperature){
        return Math.pow(10, AntoineA - (AntoineB / (temperature + AntoineC)));
    }

    public double calculateHK_Psat(SimulationRequestDTO request){
        return calculatePsat(10.023, 3986.5, 195.4, request.getFeedTemperatureKelvin());
    }

    public double calculateRelativeVolatility(double PsatA, double PsatB){
        return PsatA / PsatB;
    }

    public double calculateRelativeVolatility_nBA(SimulationRequestDTO request){
        double nBA_psat = calculatePsat(7.0673, 1454.4, 215.1, request.getFeedTemperatureKelvin());
        return calculateRelativeVolatility(nBA_psat, calculateHK_Psat(request));
    }

    public double calculateRelativeVolatility_five_CB(){
        return 1.0;
    }

    public double calculateRelativeVolatility_seven_CB(SimulationRequestDTO request){
        double seven_CB_psat = calculatePsat(10.155, 4210.8, 188.2, request.getFeedTemperatureKelvin());
        return calculateRelativeVolatility(seven_CB_psat, calculateHK_Psat(request));
    }

    public double calculateRelativeVolatility_eight_OCB(SimulationRequestDTO request){
        double eight_OCB_psat = calculatePsat(10.420, 4585.3, 180.5, request.getFeedTemperatureKelvin());
        return calculateRelativeVolatility(eight_OCB_psat, calculateHK_Psat(request));
    }

    public double calculateRelativeVolatility_five_CT(SimulationRequestDTO request){
        double five_CT_psat = calculatePsat(10.850, 5120.6, 175, request.getFeedTemperatureKelvin());
        return calculateRelativeVolatility(five_CT_psat , calculateHK_Psat(request));
    }

    public double calculateLatentHeat(SimulationRequestDTO request, double criticalTemperature, double boilingTemperature, double referenceLatentHeat){
        double first_param = ((1 - request.getFeedTemperatureKelvin() / criticalTemperature)/(1 - boilingTemperature / criticalTemperature));
        return referenceLatentHeat * Math.pow(first_param, 0.38);
    }

    public double calculateOverallLatentHeat(SimulationRequestDTO request){
        double nBA_TB = 418;
        double nBA_TC = 658;
        double nBA_RefLatentHeat = 38;

        double five_CB_TB = 634.6;
        double five_CB_TC = 948;
        double five_CB_RefLatentHeat = 70;

        double latentHeatNBA = calculateLatentHeat(request, nBA_TC, nBA_TB, nBA_RefLatentHeat);
        double latentHeatFiveCB = calculateLatentHeat(request, five_CB_TC, five_CB_TB, five_CB_RefLatentHeat);
        double nBAVaporFraction = massService.vaporFractionLK(request);
        double five_CBVaporFraction = massService.vaporFractionHK(request);

        return latentHeatNBA * nBAVaporFraction + latentHeatFiveCB * five_CBVaporFraction;
    }

    public double findBoilingTemperatureLKEqualsColumnPressure(SimulationRequestDTO request){
        double upperBound = 353;
        double lowerBound = 333;
        double tolerance = 1E-4;
//Bisection Method
        while(upperBound - lowerBound > tolerance){

            double midT = (lowerBound + upperBound) / 2;
            double nBA_psat = calculatePsat(7.0673, 1454.4, 215.1, midT);

            if(nBA_psat > request.getColumnPressure()){
                upperBound = midT;
            }
            else{
                lowerBound = midT;
            }

        }

        return (lowerBound + upperBound) / 2;
    }


}
