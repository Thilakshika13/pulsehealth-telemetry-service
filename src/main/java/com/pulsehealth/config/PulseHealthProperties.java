package com.pulsehealth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "pulsehealth")
public class PulseHealthProperties {

    private Aws aws = new Aws();
    private Services services = new Services();

    @Data
    public static class Aws {
        private String region;
        private Dynamodb dynamodb = new Dynamodb();
        private Kinesis kinesis = new Kinesis();
        private boolean mockMode;
    }

    @Data
    public static class Dynamodb {
        private String tableName;
    }

    @Data
    public static class Kinesis {
        private String streamName;
    }

    @Data
    public static class Services {
        private String deviceServiceUrl;
    }
}