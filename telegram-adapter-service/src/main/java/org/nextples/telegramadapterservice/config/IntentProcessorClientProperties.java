package org.nextples.telegramadapterservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "intent-processor.client")
public class IntentProcessorClientProperties {

    private String baseUrl = "http://localhost:8084";
    private String processPath = "/api/v1/process";
    private int connectTimeoutMs = 3000;
    private int readTimeoutMs = 10000;
}
