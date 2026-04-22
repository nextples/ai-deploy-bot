package org.nextples.gitlabadapterservice.infrastructure.auth.dto;

import java.util.List;

public class ResolveTokenRequest {

    private final String telegramUserId;
    private final List<String> requiredScopes;

    public ResolveTokenRequest(String telegramUserId, List<String> requiredScopes) {
        this.telegramUserId = telegramUserId;
        this.requiredScopes = requiredScopes;
    }

    public String getTelegramUserId() {
        return telegramUserId;
    }

    public List<String> getRequiredScopes() {
        return requiredScopes;
    }
}
