package org.nextples.intentprocessor.integration.releasemanagement;

import java.util.Map;
import lombok.Getter;

@Getter
public class ReleaseManagementClientException extends RuntimeException {

    private final Map<String, Object> metadata;

    public ReleaseManagementClientException(String message, Throwable cause, Map<String, Object> metadata) {
        super(message, cause);
        this.metadata = metadata;
    }
}
