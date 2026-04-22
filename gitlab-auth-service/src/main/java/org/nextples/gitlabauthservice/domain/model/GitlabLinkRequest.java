package org.nextples.gitlabauthservice.domain.model;

import java.time.Instant;
import java.util.UUID;

public record GitlabLinkRequest(
        UUID id,
        String telegramUserId,
        String linkToken,
        String state,
        LinkRequestStatus status,
        Instant expiresAt,
        Instant createdAt,
        Instant updatedAt,
        String failureCode,
        String failureReason
) {
}
