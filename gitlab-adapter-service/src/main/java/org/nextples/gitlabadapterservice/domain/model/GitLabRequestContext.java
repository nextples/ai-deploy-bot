package org.nextples.gitlabadapterservice.domain.model;

public record GitLabRequestContext(
        GitLabAuthMode authMode,
        String actorTelegramUserId,
        String correlationId
) {

    public static GitLabRequestContext system(String correlationId) {
        return new GitLabRequestContext(GitLabAuthMode.SYSTEM, null, correlationId);
    }

    public static GitLabRequestContext user(String actorTelegramUserId, String correlationId) {
        return new GitLabRequestContext(GitLabAuthMode.USER, actorTelegramUserId, correlationId);
    }
}
