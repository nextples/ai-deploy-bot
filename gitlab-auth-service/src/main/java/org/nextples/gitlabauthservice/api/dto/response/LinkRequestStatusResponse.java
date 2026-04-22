package org.nextples.gitlabauthservice.api.dto.response;

import java.time.Instant;
import java.util.UUID;

public record LinkRequestStatusResponse(
        UUID linkRequestId,
        String telegramUserId,
        String status,
        Instant expiresAt,
        String failureCode,
        String failureReason
) {
}
