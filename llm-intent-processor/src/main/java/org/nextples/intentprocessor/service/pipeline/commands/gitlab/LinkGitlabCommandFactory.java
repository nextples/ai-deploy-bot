package org.nextples.intentprocessor.service.pipeline.commands.gitlab;

import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.model.SupportedIntent;
import org.nextples.intentprocessor.service.pipeline.dispatch.IntentCommandFactory;
import org.springframework.stereotype.Component;

@Component("LINK_GITLAB")
public class LinkGitlabCommandFactory implements IntentCommandFactory {

    @Override
    public LinkGitlabCommand create(ProcessingRequest request, NluResult nlu) {
        LinkGitlabCommand command = new LinkGitlabCommand();
        command.setIntent(SupportedIntent.LINK_GITLAB);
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
