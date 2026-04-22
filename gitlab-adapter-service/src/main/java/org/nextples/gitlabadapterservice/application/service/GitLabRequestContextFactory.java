package org.nextples.gitlabadapterservice.application.service;

import org.nextples.gitlabadapterservice.domain.model.GitLabAuthMode;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class GitLabRequestContextFactory {

    public GitLabRequestContext create(String authModeHeader, String actorTelegramUserId, String correlationId) {
        GitLabAuthMode authMode = resolveAuthMode(authModeHeader, actorTelegramUserId);
        return authMode == GitLabAuthMode.USER
                ? GitLabRequestContext.user(actorTelegramUserId, correlationId)
                : GitLabRequestContext.system(correlationId);
    }

    private GitLabAuthMode resolveAuthMode(String authModeHeader, String actorTelegramUserId) {
        if (StringUtils.hasText(authModeHeader)) {
            return GitLabAuthMode.valueOf(authModeHeader.trim().toUpperCase());
        }
        return StringUtils.hasText(actorTelegramUserId) ? GitLabAuthMode.USER : GitLabAuthMode.SYSTEM;
    }
}
