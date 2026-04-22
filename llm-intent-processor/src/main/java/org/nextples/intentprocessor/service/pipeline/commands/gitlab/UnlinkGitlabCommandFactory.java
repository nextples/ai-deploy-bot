package org.nextples.intentprocessor.service.pipeline.commands.gitlab;

import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.model.SupportedIntent;
import org.nextples.intentprocessor.service.pipeline.dispatch.IntentCommandFactory;
import org.springframework.stereotype.Component;

@Component("UNLINK_GITLAB")
public class UnlinkGitlabCommandFactory implements IntentCommandFactory {

    @Override
    public UnlinkGitlabCommand create(ProcessingRequest request, NluResult nlu) {
        UnlinkGitlabCommand command = new UnlinkGitlabCommand();
        command.setIntent(SupportedIntent.UNLINK_GITLAB);
        command.setTelegramUserId(request.getTelegramUserId());
        command.setChatId(request.getChatId());
        command.setMessageId(request.getMessageId());
        command.setOriginalText(request.getText());
        command.setCorrelationId(request.getCorrelationId());
        command.setTimestamp(request.getTimestamp());
        command.setConfidence(nlu.getConfidence());
        return command;
    }
}
