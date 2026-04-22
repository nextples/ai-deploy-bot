package org.nextples.intentprocessor.service.pipeline.commands.release;

import an.awesome.pipelinr.Command;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nextples.intentprocessor.common.util.BotMessageCatalog;
import org.nextples.intentprocessor.common.util.LogMessageCatalog;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.integration.releasemanagement.ReleaseManagementClientException;
import org.nextples.intentprocessor.integration.releasemanagement.ReleaseManagementServiceClient;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementClientResult;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InitiateReleaseHandler implements Command.Handler<InitiateReleaseCommand, ProcessingResponse> {

    private final ReleaseManagementServiceClient releaseManagementServiceClient;

    @Override
    public ProcessingResponse handle(InitiateReleaseCommand command) {
        try {
            ReleaseManagementClientResult result = releaseManagementServiceClient.initiateRelease(command);
            return switch (result.getOutcome()) {
                case SUCCESS -> ProcessingResponse.executed(
                        command.getCommandType(),
                        command.getCorrelationId(),
                        result.getMessage(),
                        result.getPayload()
                );
                case USER_ACTION_REQUIRED -> ProcessingResponse.userActionRequired(
                        command.getCommandType(),
                        command.getCorrelationId(),
                        result.getMessage(),
                        result.getPayload()
                );
                case FAILURE -> ProcessingResponse.failed(
                        command.getCommandType(),
                        command.getCorrelationId(),
                        result.getMessage(),
                        result.getPayload()
                );
            };
        } catch (ReleaseManagementClientException exception) {
            log.error(LogMessageCatalog.RELEASE_INITIATION_FAILED, command.getCorrelationId(), exception);
            Map<String, Object> metadata = new LinkedHashMap<>(exception.getMetadata());
            metadata.put("commandType", command.getCommandType());
            return ProcessingResponse.failed(
                    command.getCommandType(),
                    command.getCorrelationId(),
                    BotMessageCatalog.RELEASE_MANAGEMENT_CALL_FAILED,
                    metadata
            );
        }
    }
}
