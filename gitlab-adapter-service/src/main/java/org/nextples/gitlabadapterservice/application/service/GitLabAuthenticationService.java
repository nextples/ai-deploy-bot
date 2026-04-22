package org.nextples.gitlabadapterservice.application.service;

import java.util.List;
import java.util.Map;
import org.nextples.gitlabadapterservice.common.util.ErrorCodes;
import org.nextples.gitlabadapterservice.common.util.GitLabHeaderNames;
import org.nextples.gitlabadapterservice.config.GitLabProperties;
import org.nextples.gitlabadapterservice.domain.exception.GitLabClientException;
import org.nextples.gitlabadapterservice.domain.model.GitLabAuthMode;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.nextples.gitlabadapterservice.domain.model.ResolvedGitLabAuthentication;
import org.nextples.gitlabadapterservice.infrastructure.auth.GitlabAuthServiceClient;
import org.nextples.gitlabadapterservice.infrastructure.auth.dto.ResolveTokenResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class GitLabAuthenticationService {

    private static final List<String> USER_REQUIRED_SCOPES = List.of("api");

    private final GitLabProperties properties;
    private final GitlabAuthServiceClient gitlabAuthServiceClient;

    public GitLabAuthenticationService(GitLabProperties properties, GitlabAuthServiceClient gitlabAuthServiceClient) {
        this.properties = properties;
        this.gitlabAuthServiceClient = gitlabAuthServiceClient;
    }

    public ResolvedGitLabAuthentication resolve(GitLabRequestContext requestContext, String projectIdOrPath) {
        GitLabAuthMode authMode = requestContext != null ? requestContext.authMode() : GitLabAuthMode.SYSTEM;
        if (authMode == GitLabAuthMode.USER) {
            return resolveUserAuthentication(requestContext);
        }
        return resolveSystemAuthentication(projectIdOrPath);
    }

    private ResolvedGitLabAuthentication resolveUserAuthentication(GitLabRequestContext requestContext) {
        if (requestContext == null || !StringUtils.hasText(requestContext.actorTelegramUserId())) {
            throw new GitLabClientException(
                    ErrorCodes.AUTH_USER_CONTEXT_REQUIRED,
                    "Actor Telegram user id is required for USER mode",
                    "actorTelegramUserId is missing",
                    HttpStatus.BAD_REQUEST
            );
        }
        ResolveTokenResponse response = gitlabAuthServiceClient.resolveAccessToken(
                requestContext.actorTelegramUserId(),
                USER_REQUIRED_SCOPES
        );
        return new ResolvedGitLabAuthentication(HttpHeaders.AUTHORIZATION, "Bearer " + response.getAccessToken());
    }

    private ResolvedGitLabAuthentication resolveSystemAuthentication(String projectIdOrPath) {
        return switch (properties.getSystemAuthMode()) {
            case GROUP_TOKEN, PERSONAL_TOKEN -> new ResolvedGitLabAuthentication(
                    GitLabHeaderNames.PRIVATE_TOKEN,
                    properties.getSystemToken()
            );
            case PROJECT_TOKEN -> new ResolvedGitLabAuthentication(
                    GitLabHeaderNames.PRIVATE_TOKEN,
                    resolveProjectToken(projectIdOrPath, properties.getProjectTokens())
            );
        };
    }

    private String resolveProjectToken(String projectIdOrPath, Map<String, String> projectTokens) {
        String token = projectTokens.get(projectIdOrPath);
        if (!StringUtils.hasText(token)) {
            throw new GitLabClientException(
                    ErrorCodes.SYSTEM_TOKEN_NOT_CONFIGURED,
                    "No system project token configured for GitLab project",
                    "projectIdOrPath=" + projectIdOrPath,
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
        return token;
    }
}
