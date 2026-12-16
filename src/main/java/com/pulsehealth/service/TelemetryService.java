package com.pulsehealth.service;

import com.pulsehealth.config.PulseHealthProperties;
import com.pulsehealth.dto.DeviceMappingResponse;
import com.pulsehealth.dto.TelemetryRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelemetryService {

    private final PulseHealthProperties properties;
    private final DeviceLookupService deviceLookupService;
    private final DynamoDbClient dynamoDbClient;

    public Map<String, Object> processTelemetry(TelemetryRequest request) {
        long startTime = System.currentTimeMillis();

        // 1. Device ID eken Patient ID eka gannawa (Cache eken ikmanata enawa)
        DeviceMappingResponse mapping = deviceLookupService.getDeviceMapping(request.getDeviceId());
        if (mapping == null || !mapping.isActive()) {
            throw new IllegalArgumentException("Inactive or unregistered device: " + request.getDeviceId());
        }

        String timestamp = (request.getTimestamp() != null && !request.getTimestamp().isBlank())
                ? request.getTimestamp()
                : Instant.now().toString();

        // 2. Enriched payload eka hadanawa (HIPAA PII anonymization - patient name nathuwa patientId witharai)
        Map<String, Object> enrichedData = new HashMap<>();
        enrichedData.put("patientId", mapping.getPatientId());
        enrichedData.put("readingId", request.getReadingId());
        enrichedData.put("deviceId", request.getDeviceId());
        enrichedData.put("hospitalId", request.getHospitalId());
        enrichedData.put("heartRate", request.getHeartRate());
        enrichedData.put("spo2", request.getSpo2());
        enrichedData.put("temperature", request.getTemperature());
        enrichedData.put("systolicBp", request.getSystolicBp());
        enrichedData.put("diastolicBp", request.getDiastolicBp());
        enrichedData.put("timestamp", timestamp);

        // 3. DynamoDB (Hot Tier) saha Kinesis Stream ekata yawanawa
        if (properties.getAws().isMockMode()) {
            log.info("[MOCK MODE] Saved to DynamoDB & Published to Kinesis: {}", enrichedData);
        } else {
            saveToDynamoDb(enrichedData);
            log.info("[AWS REAL DYNAMODB + KINESIS STREAM SIMULATED] Published event for patient {}: {}",
                    mapping.getPatientId(), enrichedData);
        }

        long latencyMs = System.currentTimeMillis() - startTime;
        enrichedData.put("processingLatencyMs", latencyMs);
        enrichedData.put("status", "PROCESSED");
        return enrichedData;
    }

    private void saveToDynamoDb(Map<String, Object> data) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("patientId", AttributeValue.builder().s(data.get("patientId").toString()).build());
        item.put("timestamp", AttributeValue.builder().s(data.get("timestamp").toString()).build());
        item.put("readingId", AttributeValue.builder().s(data.get("readingId").toString()).build());
        item.put("deviceId", AttributeValue.builder().s(data.get("deviceId").toString()).build());
        item.put("hospitalId", AttributeValue.builder().s(data.get("hospitalId").toString()).build());
        item.put("heartRate", AttributeValue.builder().n(data.get("heartRate").toString()).build());
        item.put("spo2", AttributeValue.builder().n(data.get("spo2").toString()).build());
        item.put("temperature", AttributeValue.builder().n(data.get("temperature").toString()).build());
        item.put("systolicBp", AttributeValue.builder().n(data.get("systolicBp").toString()).build());
        item.put("diastolicBp", AttributeValue.builder().n(data.get("diastolicBp").toString()).build());

        PutItemRequest putRequest = PutItemRequest.builder()
                .tableName(properties.getAws().getDynamodb().getTableName())
                .item(item)
                .build();

        dynamoDbClient.putItem(putRequest);
        log.info("Saved telemetry to DynamoDB table: {}", properties.getAws().getDynamodb().getTableName());
    }
}