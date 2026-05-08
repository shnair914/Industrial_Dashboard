package com.dashboard.vacuum_distillation.unit_tests.service;

import com.dashboard.vacuum_distillation.service.MassBalanceService;
import static org.junit.jupiter.api.Assertions.*;
import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import com.dashboard.vacuum_distillation.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class MassBalanceServiceTest {

    @InjectMocks
    private MassBalanceService massService;

    @Test
    public void testConservationOfMass(){
        SimulationRequestDTO request = new SimulationRequestDTO();
        request.setFeedFlowRate(1000);
        request.setFeedCompositionLK(0.2);
        request.setFeedCompositionHK(0.2);

        double lkFeed = request.getFeedFlowRate() * request.getFeedCompositionLK();
        double hkFeed = request.getFeedFlowRate() * request.getFeedCompositionHK();
        double total_flowComb = lkFeed + hkFeed;
        double total_distillate = massService.calculateDistillateFlowHK_Five_CB(request) + massService.calculateDistillateFlowLK_NBA(request);
        double total_bottoms = massService.calculateBottomsFlowsHK_Five_CB(request) + massService.calculateBottomsFlowsLK_NBA(request);

        assertEquals(total_flowComb, (total_distillate + total_bottoms));

    }

    @Test
    public void testVaporMassFractionSumsToOne(){
        SimulationRequestDTO request = new SimulationRequestDTO();
        request.setFeedFlowRate(1000);
        request.setFeedCompositionLK(0.2);
        request.setFeedCompositionHK(0.2);

        double lkDistillateFraction = massService.vaporFractionLK(request);
        double hkDistillateFraction = massService.vaporFractionHK(request);

        assertEquals(1,lkDistillateFraction + hkDistillateFraction);
    }

}
