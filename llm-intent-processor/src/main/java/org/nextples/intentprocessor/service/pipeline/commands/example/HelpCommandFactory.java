package org.nextples.intentprocessor.service.pipeline.commands.example;

import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.model.SupportedIntent;
import org.nextples.intentprocessor.service.pipeline.dispatch.IntentCommandFactory;
import org.springframework.stereotype.Component;

@Component("HELP")
public class HelpCommandFactory implements IntentCommandFactory {

    @Override
    public HelpCommand create(
            ProcessingRequest request,
            NluResult nlu
    ) {
        HelpCommand command = new HelpCommand();
        command.setIntent(SupportedIntent.HELP);
        command.setTelegramUserId(request.getTelegramUserId());
        command.setChatId(request.getChatId());
        command.setMessageId(request.getMessageId());
        command.setOriginalText(request.getText());
        command.setCorrelationId(request.getCorrelationId());
        command.setTimestamp(request.getTimestamp());
        command.setConfidence(nlu.getConfidence());
        command.setContext(request.getContext());
        return command;
    }
}
