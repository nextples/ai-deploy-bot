package org.nextples.intentprocessor.service.pipeline.commands.example;

import an.awesome.pipelinr.Command;
import org.nextples.intentprocessor.common.util.BotMessageCatalog;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.springframework.stereotype.Component;

@Component
public class GreetHandler implements Command.Handler<GreetCommand, ProcessingResponse> {

    @Override
    public ProcessingResponse handle(GreetCommand command) {
        return ProcessingResponse.executed("GREET", null, BotMessageCatalog.GREETING_MESSAGE, null);
    }
}
