package org.nextples.intentprocessor.integration.gitlabauth;

import java.util.Collections;
import java.util.Map;
import lombok.Getter;

@Getter
public class GitlabAuthServiceClientException extends RuntimeException {

    private final Map<String, Object> metadata;

    public GitlabAuthServiceClientException(String message, Throwable cause, Map<String, Object> metadata) {
        super(message, cause);
        this.metadata = metadata == null ? Collections.emptyMap() : Collections.unmodifiableMap(metadata);
    }
}
