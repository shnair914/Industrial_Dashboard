package com.dashboard.vacuum_distillation.unit_tests.service;
import static org.junit.jupiter.api.Assertions.*;
import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import com.dashboard.vacuum_distillation.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ThermodynamicServiceTest {

    @InjectMocks
    private ThermodynamicService thermService;

    @Test
    public void testVolatilities(){
        SimulationRequestDTO request = new SimulationRequestDTO();
        request.setFeedTemperature(200);

        double volatilityLK = thermService.calculateRelativeVolatility_nBA(request);
        double volatliltyHK = thermService.calculateRelativeVolatility_five_CB();
        double volatilityseven_CB = thermService.calculateRelativeVolatility_seven_CB(request);
        double volattilityfive_CT = thermService.calculateRelativeVolatility_five_CT(request);
        double volatilityeight_OCB = thermService.calculateRelativeVolatility_eight_OCB(request);

        assertTrue(volatilityLK > volatliltyHK);
        assertTrue(volatliltyHK > volatilityseven_CB);
        assertTrue(volatliltyHK > volattilityfive_CT);
        assertTrue(volatliltyHK > volatilityeight_OCB);

    }



}
