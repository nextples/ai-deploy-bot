package org.nextples.gitlabauthservice.api.dto.response;

import java.time.Instant;

public record LinkStatusResponse(
        String telegramUserId,
        Long gitlabUserId,
        String gitlabUsername,
        String status,
        String scopeRaw,
        Instant expiresAt,
        Instant updatedAt
) {
}
