package org.nextples.intentprocessor.integration.gitlabauth;

import org.nextples.intentprocessor.integration.gitlabauth.dto.GitlabAuthClientResult;

public interface GitlabAuthServiceClient {

    GitlabAuthClientResult createLink(String telegramUserId, String correlationId);

    GitlabAuthClientResult unlink(String telegramUserId, String correlationId);
}
