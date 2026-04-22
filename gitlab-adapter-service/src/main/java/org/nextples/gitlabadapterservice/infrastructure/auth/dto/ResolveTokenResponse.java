package org.nextples.gitlabadapterservice.infrastructure.auth.dto;

import java.time.Instant;

public class ResolveTokenResponse {

    private String telegramUserId;
    private Long gitlabUserId;
    private String gitlabUsername;
    private String accessToken;
    private Instant expiresAt;
    private String scopeRaw;

    public String getTelegramUserId() {
        return telegramUserId;
    }

    public void setTelegramUserId(String telegramUserId) {
        this.telegramUserId = telegramUserId;
    }

    public Long getGitlabUserId() {
        return gitlabUserId;
    }

    public void setGitlabUserId(Long gitlabUserId) {
        this.gitlabUserId = gitlabUserId;
    }

    public String getGitlabUsername() {
        return gitlabUsername;
    }

    public void setGitlabUsername(String gitlabUsername) {
        this.gitlabUsername = gitlabUsername;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getScopeRaw() {
        return scopeRaw;
    }

    public void setScopeRaw(String scopeRaw) {
        this.scopeRaw = scopeRaw;
    }
}
