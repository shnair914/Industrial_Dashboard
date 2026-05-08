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
public class EnergyServiceTest {

    @Mock
    private MassBalanceService massService;

    @Mock
    private ThermodynamicService thermService;

    @InjectMocks
    private EnergyService energyService;

    @Test
    public void testCalculateTotalEnergy(){
        SimulationRequestDTO request = new SimulationRequestDTO();
        request.setRefluxRatio(4);

        when(massService.calculateDistillateFlowLK_NBA(request)).thenReturn(200.0);
        when(massService.calculateDistillateFlowHK_Five_CB(request)).thenReturn(300.0);
        when(thermService.calculateOverallLatentHeat(request)).thenReturn(20000.0);

        double totalEnergy = energyService.totalEnergy(request);

        assertTrue(totalEnergy > 0);

        verify(massService).calculateDistillateFlowLK_NBA(request);
        verify(massService).calculateDistillateFlowHK_Five_CB(request);
        verify(thermService).calculateOverallLatentHeat(request);

    }

    @Test
    public void testDoesHigherRefluxMeanMoreEnergy(){
        SimulationRequestDTO request = new SimulationRequestDTO();
        request.setRefluxRatio(4);
        SimulationRequestDTO requestTheSecond = new SimulationRequestDTO();
        requestTheSecond.setRefluxRatio(6);

        when(massService.calculateDistillateFlowLK_NBA(request)).thenReturn(200.0);
        when(massService.calculateDistillateFlowHK_Five_CB(request)).thenReturn(300.0);
        when(thermService.calculateOverallLatentHeat(request)).thenReturn(20000.0);

        when(massService.calculateDistillateFlowLK_NBA(requestTheSecond)).thenReturn(200.0);
        when(massService.calculateDistillateFlowHK_Five_CB(requestTheSecond)).thenReturn(300.0);
        when(thermService.calculateOverallLatentHeat(requestTheSecond)).thenReturn(20000.0);

        double totalEnergy = energyService.totalEnergy(request);
        double totalEnergyTwo = energyService.totalEnergy(requestTheSecond);

        System.out.println(totalEnergyTwo);
        System.out.println(totalEnergy);

        assertTrue(totalEnergyTwo > totalEnergy);

        verify(massService).calculateDistillateFlowLK_NBA(request);
        verify(massService).calculateDistillateFlowHK_Five_CB(request);
        verify(thermService).calculateOverallLatentHeat(request);

        verify(massService).calculateDistillateFlowLK_NBA(requestTheSecond);
        verify(massService).calculateDistillateFlowHK_Five_CB(requestTheSecond);
        verify(thermService).calculateOverallLatentHeat(requestTheSecond);

    }



}
