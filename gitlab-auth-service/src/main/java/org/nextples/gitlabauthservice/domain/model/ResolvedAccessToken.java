package org.nextples.gitlabauthservice.domain.model;

import java.time.Instant;

public record ResolvedAccessToken(
        String telegramUserId,
        Long gitlabUserId,
        String gitlabUsername,
        String accessToken,
        Instant expiresAt,
        String scopeRaw
) {
}
