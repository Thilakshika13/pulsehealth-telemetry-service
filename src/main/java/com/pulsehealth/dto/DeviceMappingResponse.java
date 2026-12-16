package com.pulsehealth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceMappingResponse {
    private String deviceId;
    private String patientId;
    private String hospitalId;
    private boolean active;
}