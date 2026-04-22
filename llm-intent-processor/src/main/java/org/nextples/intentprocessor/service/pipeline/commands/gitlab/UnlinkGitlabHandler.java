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
public class UnlinkGitlabHandler implements Command.Handler<UnlinkGitlabCommand, ProcessingResponse> {

    private final GitlabAuthServiceClient gitlabAuthServiceClient;

    @Override
    public ProcessingResponse handle(UnlinkGitlabCommand command) {
        try {
            GitlabAuthClientResult result = gitlabAuthServiceClient.unlink(
                    command.getTelegramUserId(),
                    command.getCorrelationId()
            );
            return ProcessingResponse.executed(
                    command.getCommandType(),
                    command.getCorrelationId(),
                    result.getMessage(),
                    result.getMetadata()
            );
        } catch (GitlabAuthServiceClientException exception) {
            log.error(LogMessageCatalog.GITLAB_UNLINK_FAILED, command.getCorrelationId(), exception);
            Map<String, Object> metadata = new LinkedHashMap<>(exception.getMetadata());
            metadata.put("commandType", command.getCommandType());

            if (UserFacingMessageResolver.isGitlabAlreadyUnlinked(metadata)) {
                metadata.put("linkStatus", "UNLINKED");
                return ProcessingResponse.executed(
                        command.getCommandType(),
                        command.getCorrelationId(),
                        UserFacingMessageResolver.gitlabUnlinkMessage(metadata),
                        metadata
                );
            }

            return ProcessingResponse.failed(
                    command.getCommandType(),
                    command.getCorrelationId(),
                    UserFacingMessageResolver.gitlabUnlinkMessage(metadata),
                    metadata
            );
        }
    }
}
