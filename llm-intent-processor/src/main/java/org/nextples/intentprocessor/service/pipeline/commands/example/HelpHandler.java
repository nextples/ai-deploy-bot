package org.nextples.intentprocessor.service.pipeline.commands.example;

import an.awesome.pipelinr.Command;
import org.nextples.intentprocessor.common.util.BotMessageCatalog;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.springframework.stereotype.Component;

@Component
public class HelpHandler implements Command.Handler<HelpCommand, ProcessingResponse> {

    @Override
    public ProcessingResponse handle(HelpCommand command) {
        return ProcessingResponse.executed(
                command.getCommandType(),
                command.getCorrelationId(),
                BotMessageCatalog.HELP_MESSAGE,
                null
        );
    }
}
