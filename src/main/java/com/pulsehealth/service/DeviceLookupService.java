package com.pulsehealth.service;

import com.pulsehealth.config.PulseHealthProperties;
import com.pulsehealth.dto.DeviceMappingResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceLookupService {

    private final PulseHealthProperties properties;
    private final RestClient restClient = RestClient.create();

    @Value("${pulsehealth.device-service.url:http://localhost:8081}")
    private String deviceServiceUrl;

    @Cacheable(value = "deviceMappings", key = "#deviceId")
    public DeviceMappingResponse getDeviceMapping(String deviceId) {
        log.info("Cache MISS for deviceId: {} - Fetching mapping...", deviceId);

        if (properties.getAws().isMockMode()) {
            return createFallbackMapping(deviceId);
        }

        try {
            String url = deviceServiceUrl + "/api/v1/devices/" + deviceId;
            return restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(DeviceMappingResponse.class);
        } catch (Exception e) {
            log.warn("Device Service unreachable ({}). Using resilient fallback mapping for deviceId: {}",
                    e.getMessage(), deviceId);
            return createFallbackMapping(deviceId);
        }
    }

    private DeviceMappingResponse createFallbackMapping(String deviceId) {
        DeviceMappingResponse response = new DeviceMappingResponse();
        response.setDeviceId(deviceId);
        response.setPatientId("PAT-" + Math.abs(deviceId.hashCode()));
        response.setHospitalId("HOSP-01");
        response.setActive(true);
        return response;
    }
}