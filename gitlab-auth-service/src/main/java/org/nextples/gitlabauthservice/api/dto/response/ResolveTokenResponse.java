package org.nextples.gitlabauthservice.api.dto.response;

import java.time.Instant;

public record ResolveTokenResponse(
        String telegramUserId,
        Long gitlabUserId,
        String gitlabUsername,
        String accessToken,
        Instant expiresAt,
        String scopeRaw
) {
}
