package com.dashboard.vacuum_distillation.mapper;

import com.dashboard.vacuum_distillation.dto.SimulationRequestDTO;
import com.dashboard.vacuum_distillation.dto.SimulationResponseDTO;
import com.dashboard.vacuum_distillation.dto.SimulationRunDTO;
import com.dashboard.vacuum_distillation.model.SimulationRun;
import org.springframework.stereotype.Component;

@Component
public class SimulationRunWrapper {

    public SimulationRun toEntity(SimulationRequestDTO request, SimulationResponseDTO response, String simulationName){

        SimulationRun run = new SimulationRun();
        run.setSimulationName(simulationName);

//        setInputs
        run.setRefluxRatio(request.getRefluxRatio());
        run.setColumnPressure(request.getColumnPressure());
        run.setFeedFlowRate(request.getFeedFlowRate());
        run.setFeedCompositionLK(request.getFeedCompositionLK());
        run.setFeedCompositionHK(request.getFeedCompositionHK());
        run.setFeedCompositionSevenCb(request.getFeedComposition_seven_cb());
        run.setFeedCompositionEightOcb(request.getFeedComposition_eight_ocb());
        run.setFeedCompositionFiveCt(request.getFeedComposition_five_ct());
        run.setFeedTemperature(request.getFeedTemperature());

//        setOutputs
        run.setDistillateFlowRateHK(response.getDistillateFlowRateHK());
        run.setDistillateFlowRateLK(response.getDistillateFlowRateLK());
        run.setVaporFractionHK(response.getVaporFractionHK());
        run.setVaporFractionLK(response.getVaporFractionLK());
        run.setMinReflux(response.getMinReflux());
        run.setMinNumberOfStages(response.getMinNumberOfStages());
        run.setNumberOfStages(response.getNumberOfStages());
        run.setInstallationCost(response.getInstallationCost());
        run.setOperatingCost(response.getOperatingCost());
        run.setTotalCost(response.getTotalCost());
        run.setReboilerDuty(response.getReboilerDuty());
        run.setTotalEnergy(response.getTotalEnergy());

        return run;

    }

    public SimulationRunDTO toDTO(SimulationRun run){
        SimulationRunDTO dto = new SimulationRunDTO();

        dto.setId(run.getId());
        dto.setCreatedAt(run.getCreatedAt());
        dto.setSimulationName(run.getSimulationName());

        SimulationRequestDTO inputs = new SimulationRequestDTO();
        inputs.setRefluxRatio(run.getRefluxRatio());
        inputs.setColumnPressure(run.getColumnPressure());
        inputs.setFeedFlowRate(run.getFeedFlowRate());
        inputs.setFeedCompositionLK(run.getFeedCompositionLK());
        inputs.setFeedCompositionHK(run.getFeedCompositionHK());
        inputs.setFeedComposition_seven_cb(run.getFeedCompositionSevenCb());
        inputs.setFeedComposition_eight_ocb(run.getFeedCompositionEightOcb());
        inputs.setFeedComposition_five_ct(run.getFeedCompositionFiveCt());
        inputs.setFeedTemperature(run.getFeedTemperature());

        SimulationResponseDTO outputs = new SimulationResponseDTO();
        outputs.setDistillateFlowRateHK(run.getDistillateFlowRateHK());
        outputs.setDistillateFlowRateLK(run.getDistillateFlowRateLK());
        outputs.setVaporFractionHK(run.getVaporFractionHK());
        outputs.setVaporFractionLK(run.getVaporFractionLK());
        outputs.setMinReflux(run.getMinReflux());
        outputs.setMinNumberOfStages(run.getMinNumberOfStages());
        outputs.setNumberOfStages(run.getNumberOfStages());
        outputs.setInstallationCost(run.getInstallationCost());
        outputs.setOperatingCost(run.getOperatingCost());
        outputs.setTotalCost(run.getTotalCost());
        outputs.setReboilerDuty(run.getReboilerDuty());
        outputs.setTotalEnergy(run.getTotalEnergy());

        dto.setInputs(inputs);
        dto.setOutputs(outputs);
        return dto;
    }
}
