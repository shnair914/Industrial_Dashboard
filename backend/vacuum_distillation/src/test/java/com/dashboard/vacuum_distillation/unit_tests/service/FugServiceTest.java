package com.dashboard.vacuum_distillation.unit_tests.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import com.dashboard.vacuum_distillation.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class FugServiceTest {

    @Mock
    private MassBalanceService massService;

    @Mock
    private ThermodynamicService thermService;

    @InjectMocks
    private FUGService fugService;

    @Test
    public void calculateTotalStages(){
        SimulationRequestDTO request = new SimulationRequestDTO();
        request.setRefluxRatio(5);
        request.setFeedComposition_five_ct(0.2);
        request.setFeedComposition_eight_ocb(0.2);
        request.setFeedCompositionHK(0.2);
        request.setFeedComposition_seven_cb(0.2);
        request.setFeedCompositionLK(0.2);

        when(massService.calculateDistillateFlowHK_Five_CB(request)).thenReturn(50.0);
        when(massService.calculateDistillateFlowLK_NBA(request)).thenReturn(950.0);
        when(massService.calculateBottomsFlowsHK_Five_CB(request)).thenReturn(950.0);
        when(massService.calculateBottomsFlowsLK_NBA(request)).thenReturn(50.0);

        when(thermService.calculateRelativeVolatility_eight_OCB(request)).thenReturn(0.7);
        when(thermService.calculateRelativeVolatility_five_CB()).thenReturn(1.0);
        when(thermService.calculateRelativeVolatility_five_CT(request)).thenReturn(0.2);
        when(thermService.calculateRelativeVolatility_nBA(request)).thenReturn(3.1);
        when(thermService.calculateRelativeVolatility_seven_CB(request)).thenReturn(0.4);

        int nMin = fugService.Fensky_Nmin(request);
        double rMin = fugService.Underwood_Rmin(request);
        int stages = fugService.Gilliland(request);
        System.out.println(nMin);
        System.out.println(rMin);
        System.out.println(stages);

        assertTrue(stages > 0);

        verify(massService, times(8)).calculateDistillateFlowHK_Five_CB(request);
        verify(massService, times(8)).calculateDistillateFlowLK_NBA(request);
        verify(massService, times(2)).calculateBottomsFlowsHK_Five_CB(request);
        verify(massService, times(2)).calculateBottomsFlowsLK_NBA(request);

        verify(thermService, times(64)).calculateRelativeVolatility_eight_OCB(request);
        verify(thermService, times(72)).calculateRelativeVolatility_five_CB();
        verify(thermService, times(64)).calculateRelativeVolatility_five_CT(request);
        verify(thermService, times(72)).calculateRelativeVolatility_nBA(request);
        verify(thermService, times(64)).calculateRelativeVolatility_seven_CB(request);

    }

    @Test
    public void testDoesHigherRefluxMeanLessStages(){
        SimulationRequestDTO request = new SimulationRequestDTO();
        request.setRefluxRatio(5);
        request.setFeedComposition_five_ct(0.2);
        request.setFeedComposition_eight_ocb(0.2);
        request.setFeedCompositionHK(0.2);
        request.setFeedComposition_seven_cb(0.2);
        request.setFeedCompositionLK(0.2);

        SimulationRequestDTO request1 = new SimulationRequestDTO();
        request1.setRefluxRatio(10);
        request1.setFeedComposition_five_ct(0.2);
        request1.setFeedComposition_eight_ocb(0.2);
        request1.setFeedCompositionHK(0.2);
        request1.setFeedComposition_seven_cb(0.2);
        request1.setFeedCompositionLK(0.2);

        when(massService.calculateDistillateFlowHK_Five_CB(request)).thenReturn(50.0);
        when(massService.calculateDistillateFlowLK_NBA(request)).thenReturn(950.0);
        when(massService.calculateBottomsFlowsHK_Five_CB(request)).thenReturn(950.0);
        when(massService.calculateBottomsFlowsLK_NBA(request)).thenReturn(50.0);

        when(thermService.calculateRelativeVolatility_eight_OCB(request)).thenReturn(0.7);
        when(thermService.calculateRelativeVolatility_five_CB()).thenReturn(1.0);
        when(thermService.calculateRelativeVolatility_five_CT(request)).thenReturn(0.2);
        when(thermService.calculateRelativeVolatility_nBA(request)).thenReturn(3.1);
        when(thermService.calculateRelativeVolatility_seven_CB(request)).thenReturn(0.4);


        when(massService.calculateDistillateFlowHK_Five_CB(request1)).thenReturn(50.0);
        when(massService.calculateDistillateFlowLK_NBA(request1)).thenReturn(950.0);
        when(massService.calculateBottomsFlowsHK_Five_CB(request1)).thenReturn(950.0);
        when(massService.calculateBottomsFlowsLK_NBA(request1)).thenReturn(50.0);

        when(thermService.calculateRelativeVolatility_eight_OCB(request1)).thenReturn(0.7);
        when(thermService.calculateRelativeVolatility_five_CB()).thenReturn(1.0);
        when(thermService.calculateRelativeVolatility_five_CT(request1)).thenReturn(0.2);
        when(thermService.calculateRelativeVolatility_nBA(request1)).thenReturn(3.1);
        when(thermService.calculateRelativeVolatility_seven_CB(request1)).thenReturn(0.4);


        int lowRStages = fugService.Gilliland(request);
        int highRStages = fugService.Gilliland(request1);


        assertTrue(lowRStages > highRStages);

        verify(massService, times(4)).calculateDistillateFlowHK_Five_CB(request);
        verify(massService, times(4)).calculateDistillateFlowLK_NBA(request);
        verify(massService, times(1)).calculateBottomsFlowsHK_Five_CB(request);
        verify(massService, times(1)).calculateBottomsFlowsLK_NBA(request);

        verify(thermService, times(32)).calculateRelativeVolatility_eight_OCB(request);
        verify(thermService, times(72)).calculateRelativeVolatility_five_CB();
        verify(thermService, times(32)).calculateRelativeVolatility_five_CT(request);
        verify(thermService, times(36)).calculateRelativeVolatility_nBA(request);
        verify(thermService, times(32)).calculateRelativeVolatility_seven_CB(request);

        verify(massService, times(4)).calculateDistillateFlowHK_Five_CB(request1);
        verify(massService, times(4)).calculateDistillateFlowLK_NBA(request1);
        verify(massService, times(1)).calculateBottomsFlowsHK_Five_CB(request1);
        verify(massService, times(1)).calculateBottomsFlowsLK_NBA(request1);

        verify(thermService, times(32)).calculateRelativeVolatility_eight_OCB(request1);
        verify(thermService, times(32)).calculateRelativeVolatility_five_CT(request1);
        verify(thermService, times(36)).calculateRelativeVolatility_nBA(request1);
        verify(thermService, times(32)).calculateRelativeVolatility_seven_CB(request1);
    }
}
