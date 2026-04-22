package org.nextples.gitlabadapterservice.api.dto.response;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ErrorResponse {

    String code;
    String message;
    String details;
    Instant timestamp;
    String correlationId;
}
