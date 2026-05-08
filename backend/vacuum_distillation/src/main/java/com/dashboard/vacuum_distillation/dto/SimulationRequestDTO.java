package com.dashboard.vacuum_distillation.dto;
import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

@Getter
@Setter
public class SimulationRequestDTO {
    private double refluxRatio;
    @DecimalMin(value = "25.0", message = "Pressure must be at least 25 mmHg")
    @DecimalMax(value = "100.0", message= "Pressure must not exceed 100 mmHg")
    private double columnPressure;
    private double feedFlowRate;
    private double feedCompositionLK;
    private double feedCompositionHK;
    private double feedComposition_seven_cb;
    private double feedComposition_eight_ocb;
    private double feedComposition_five_ct;
    @DecimalMin(value="40.0", message = "Temperature must be at least 40 celsius")
    @DecimalMax(value="60.0", message = "Temperature must not exceed 60 celsius")
    private double feedTemperature;
    private final double distillateLKRecovery = 0.995;
    private final double bottomsHKRecovery = 0.98;

    public double getFeedTemperatureKelvin() {
        return feedTemperature + 273.15;
    }

}
