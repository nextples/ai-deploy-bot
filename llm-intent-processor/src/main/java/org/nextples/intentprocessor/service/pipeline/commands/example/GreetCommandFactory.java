package org.nextples.intentprocessor.service.pipeline.commands.example;

import an.awesome.pipelinr.Command;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.service.pipeline.dispatch.IntentCommandFactory;
import org.springframework.stereotype.Component;

@Component("greet")
public class GreetCommandFactory implements IntentCommandFactory {
    @Override
    public Command<ProcessingResponse> create(ProcessingRequest request, NluResult nlu) {
        return new GreetCommand();
    }
}
