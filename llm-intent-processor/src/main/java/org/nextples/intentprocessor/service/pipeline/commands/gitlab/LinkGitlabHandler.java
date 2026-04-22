package org.nextples.intentprocessor.service.pipeline.commands.gitlab;

import an.awesome.pipelinr.Command;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nextples.intentprocessor.common.util.LogMessageCatalog;
import org.nextples.intentprocessor.common.util.UserFacingMessageResolver;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.integration.gitlabauth.GitlabAuthServiceClient;
import org.nextples.intentprocessor.integration.gitlabauth.GitlabAuthServiceClientException;
import org.nextples.intentprocessor.integration.gitlabauth.dto.GitlabAuthClientResult;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkGitlabHandler implements Command.Handler<LinkGitlabCommand, ProcessingResponse> {

    private final GitlabAuthServiceClient gitlabAuthServiceClient;

    @Override
    public ProcessingResponse handle(LinkGitlabCommand command) {
        try {
            GitlabAuthClientResult result = gitlabAuthServiceClient.createLink(
                    command.getTelegramUserId(),
                    command.getCorrelationId()
            );
            return ProcessingResponse.userActionRequired(
                    command.getCommandType(),
                    command.getCorrelationId(),
                    result.getMessage(),
                    result.getUrl(),
                    result.getMetadata()
            );
        } catch (GitlabAuthServiceClientException exception) {
            log.error(LogMessageCatalog.GITLAB_LINK_INITIATION_FAILED, command.getCorrelationId(), exception);
            Map<String, Object> metadata = new LinkedHashMap<>(exception.getMetadata());
            metadata.put("commandType", command.getCommandType());
            return ProcessingResponse.failed(
                    command.getCommandType(),
                    command.getCorrelationId(),
                    UserFacingMessageResolver.gitlabAuthMessage(metadata),
                    metadata
            );
        }
    }
}
