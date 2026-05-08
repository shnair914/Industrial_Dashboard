package com.dashboard.vacuum_distillation.unit_tests.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import com.dashboard.vacuum_distillation.service.FUGService;
import com.dashboard.vacuum_distillation.service.ThermodynamicService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.dashboard.vacuum_distillation.service.CostService;

@ExtendWith(MockitoExtension.class)
public class CostServiceTest {

    @Mock
    private FUGService fugService;

    @Mock
    private ThermodynamicService thermService;

    @InjectMocks
    private CostService costService;

    @Test
    public void testCalculateTotalAnnualCost(){

        SimulationRequestDTO request = new SimulationRequestDTO();
        request.setRefluxRatio(4);
        request.setFeedFlowRate(100);
        request.setFeedTemperature(100);

        when(fugService.Gilliland(request)).thenReturn(20);
        when(thermService.findBoilingTemperatureLKEqualsColumnPressure(request)).thenReturn(300.0);

        double totalCost = costService.calculateTotalAnnualCost(request);

        assertTrue(totalCost > 0);

        verify(fugService).Gilliland(request);
        verify(thermService).findBoilingTemperatureLKEqualsColumnPressure(request);
    }

}
