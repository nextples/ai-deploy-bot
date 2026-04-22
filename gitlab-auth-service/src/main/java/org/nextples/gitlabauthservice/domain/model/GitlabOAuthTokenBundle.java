package org.nextples.gitlabauthservice.domain.model;

import java.time.Instant;
import java.util.Set;

public record GitlabOAuthTokenBundle(
        String accessToken,
        String refreshToken,
        String scopeRaw,
        Set<String> scopes,
        Instant expiresAt
) {
}
