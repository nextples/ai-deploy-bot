package org.nextples.gitlabauthservice.domain.model;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record GitlabAccountLink(
        UUID id,
        String telegramUserId,
        Long gitlabUserId,
        String gitlabUsername,
        LinkStatus status,
        String accessToken,
        String refreshToken,
        String scopeRaw,
        Set<String> scopes,
        Instant expiresAt,
        Instant linkedAt,
        Instant updatedAt,
        Instant lastRefreshedAt,
        Instant unlinkedAt,
        String lastErrorCode,
        String lastErrorDetails
) {
}
