package org.nextples.telegramadapterservice.infrastructure.intent.dto;

import java.util.Collections;
import java.util.Map;
import lombok.Data;

@Data
public class IntentProcessorResponse {

    private boolean success;
    private String commandType;
    private IntentProcessorStatus status;
    private String correlationId;
    private String message;
    private String url;
    private Map<String, Object> metadata = Collections.emptyMap();
}
