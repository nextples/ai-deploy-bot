package org.nextples.intentprocessor.service.pipeline.commands.release;

import java.util.Map;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.model.SupportedIntent;
import org.nextples.intentprocessor.service.pipeline.dispatch.IntentCommandFactory;
import org.springframework.stereotype.Component;

@Component("GET_RELEASE_STATUS")
public class GetReleaseStatusCommandFactory implements IntentCommandFactory {

    @Override
    public GetReleaseStatusCommand create(ProcessingRequest request, NluResult nlu) {
        Map<String, String> arguments = nlu.getArguments();

        GetReleaseStatusCommand command = new GetReleaseStatusCommand();
        command.setIntent(SupportedIntent.GET_RELEASE_STATUS);
        command.setTelegramUserId(request.getTelegramUserId());
        command.setChatId(request.getChatId());
        command.setMessageId(request.getMessageId());
        command.setOriginalText(request.getText());
        command.setCorrelationId(request.getCorrelationId());
        command.setTimestamp(request.getTimestamp());
        command.setConfidence(nlu.getConfidence());
        command.setReleaseVersion(resolveArgument(arguments, "releaseVersion"));
        command.setPipelineId(resolveLongArgument(arguments, "pipelineId"));
        return command;
    }

    private String resolveArgument(Map<String, String> arguments, String key) {
        if (arguments == null || arguments.isEmpty()) {
            return null;
        }
        String value = arguments.get(key);
        return value != null && !value.isBlank() ? value : null;
    }

    private Long resolveLongArgument(Map<String, String> arguments, String key) {
        String value = resolveArgument(arguments, key);
        if (value == null) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
