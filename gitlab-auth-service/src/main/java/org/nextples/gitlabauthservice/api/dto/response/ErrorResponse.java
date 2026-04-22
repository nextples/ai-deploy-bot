package org.nextples.gitlabauthservice.api.dto.response;

import java.time.Instant;

public record ErrorResponse(
        String code,
        String message,
        String details,
        Instant timestamp
) {
}
