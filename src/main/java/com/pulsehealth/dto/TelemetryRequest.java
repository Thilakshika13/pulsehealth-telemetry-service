package com.pulsehealth.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TelemetryRequest {

    @NotBlank(message = "Reading ID is required")
    private String readingId;

    @NotBlank(message = "Device ID is required")
    private String deviceId;

    @NotBlank(message = "Hospital ID is required")
    private String hospitalId;

    @NotNull(message = "Heart rate is required")
    @Min(value = 20, message = "Heart rate must be at least 20 bpm")
    @Max(value = 250, message = "Heart rate cannot exceed 250 bpm")
    private Integer heartRate;

    @NotNull(message = "SpO2 is required")
    @Min(value = 50, message = "SpO2 must be at least 50%")
    @Max(value = 100, message = "SpO2 cannot exceed 100%")
    private Integer spo2;

    @NotNull(message = "Temperature is required")
    @DecimalMin(value = "30.0", message = "Temperature must be at least 30.0 C")
    @DecimalMax(value = "45.0", message = "Temperature cannot exceed 45.0 C")
    private Double temperature;

    @NotNull(message = "Systolic BP is required")
    @Min(value = 50, message = "Systolic BP too low")
    @Max(value = 250, message = "Systolic BP too high")
    private Integer systolicBp;

    @NotNull(message = "Diastolic BP is required")
    @Min(value = 30, message = "Diastolic BP too low")
    @Max(value = 180, message = "Diastolic BP too high")
    private Integer diastolicBp;

    private String timestamp;
}