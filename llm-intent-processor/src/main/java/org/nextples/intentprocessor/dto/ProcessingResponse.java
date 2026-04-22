package org.nextples.intentprocessor.dto;

import java.util.Collections;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessingResponse {

    private boolean success;
    private String commandType;
    private ProcessingStatus status;
    private String correlationId;
    private String message;
    private String url;
    @Builder.Default
    private Map<String, Object> metadata = Collections.emptyMap();

    public static ProcessingResponse executed(
            String commandType,
            String correlationId,
            String message,
            Map<String, Object> metadata
    ) {
        return executed(commandType, correlationId, message, null, metadata);
    }

    public static ProcessingResponse executed(
            String commandType,
            String correlationId,
            String message,
            String url,
            Map<String, Object> metadata
    ) {
        return ProcessingResponse.builder()
                .success(true)
                .commandType(commandType)
                .status(ProcessingStatus.SUCCESS)
                .correlationId(correlationId)
                .message(message)
                .url(url)
                .metadata(metadata == null ? Collections.emptyMap() : metadata)
                .build();
    }

    public static ProcessingResponse rejected(String commandType, String correlationId, String message) {
        return ProcessingResponse.builder()
                .success(false)
                .commandType(commandType)
                .status(ProcessingStatus.REJECTED)
                .correlationId(correlationId)
                .message(message)
                .build();
    }

    public static ProcessingResponse failed(
            String commandType,
            String correlationId,
            String message,
            Map<String, Object> metadata
    ) {
        return failed(commandType, correlationId, message, null, metadata);
    }

    public static ProcessingResponse failed(
            String commandType,
            String correlationId,
            String message,
            String url,
            Map<String, Object> metadata
    ) {
        return ProcessingResponse.builder()
                .success(false)
                .commandType(commandType)
                .status(ProcessingStatus.FAILED)
                .correlationId(correlationId)
                .message(message)
                .url(url)
                .metadata(metadata == null ? Collections.emptyMap() : metadata)
                .build();
    }

    public static ProcessingResponse notRecognized(String correlationId, String message) {
        return ProcessingResponse.builder()
                .success(false)
                .commandType("UNKNOWN")
                .status(ProcessingStatus.NOT_RECOGNIZED)
                .correlationId(correlationId)
                .message(message)
                .build();
    }

    public static ProcessingResponse userActionRequired(
            String commandType,
            String correlationId,
            String message,
            Map<String, Object> metadata
    ) {
        return userActionRequired(commandType, correlationId, message, null, metadata);
    }

    public static ProcessingResponse userActionRequired(
            String commandType,
            String correlationId,
            String message,
            String url,
            Map<String, Object> metadata
    ) {
        return ProcessingResponse.builder()
                .success(false)
                .commandType(commandType)
                .status(ProcessingStatus.USER_ACTION_REQUIRED)
                .correlationId(correlationId)
                .message(message)
                .url(url)
                .metadata(metadata == null ? Collections.emptyMap() : metadata)
                .build();
    }
}
