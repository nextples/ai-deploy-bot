package org.nextples.intentprocessor.service.pipeline.commands.release;

import java.util.Map;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.model.SourceMode;
import org.nextples.intentprocessor.model.SupportedIntent;
import org.nextples.intentprocessor.service.pipeline.dispatch.IntentCommandFactory;
import org.springframework.stereotype.Component;

@Component("INITIATE_RELEASE")
public class InitiateReleaseCommandFactory implements IntentCommandFactory {

    @Override
    public InitiateReleaseCommand create(ProcessingRequest request, NluResult nlu) {
        Map<String, String> arguments = nlu.getArguments();

        InitiateReleaseCommand command = new InitiateReleaseCommand();
        command.setIntent(SupportedIntent.INITIATE_RELEASE);
        command.setTelegramUserId(request.getTelegramUserId());
        command.setChatId(request.getChatId());
        command.setMessageId(request.getMessageId());
        command.setOriginalText(request.getText());
        command.setCorrelationId(request.getCorrelationId());
        command.setTimestamp(request.getTimestamp());
        command.setConfidence(nlu.getConfidence());
        command.setTargetEnvironment(resolveArgument(arguments, "targetEnvironment", "environment"));
        command.setSourceMode(SourceMode.from(resolveArgument(arguments, "sourceMode"))
                .orElse(SourceMode.DEFAULT_BRANCHES));
        command.setRequestedProjectGroup(resolveArgument(arguments, "requestedProjectGroup"));
        command.setReleaseScope(resolveArgument(arguments, "releaseScope"));
        return command;
    }

    private String resolveArgument(Map<String, String> arguments, String... keys) {
        if (arguments == null || arguments.isEmpty()) {
            return null;
        }
        for (String key : keys) {
            String value = arguments.get(key);
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
