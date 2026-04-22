package org.nextples.intentprocessor.service.pipeline.middleware;

import an.awesome.pipelinr.Command;
import lombok.RequiredArgsConstructor;
import org.nextples.intentprocessor.config.IntentProcessorProperties;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.service.pipeline.commands.AbstractIntentCommand;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
@RequiredArgsConstructor
public class ConfidenceMiddleware implements Command.Middleware {

    private final IntentProcessorProperties properties;

    @Override
    @SuppressWarnings("unchecked")
    public <R, C extends Command<R>> R invoke(C command, Next<R> next) {
        if (!(command instanceof AbstractIntentCommand intentCommand)) {
            return next.invoke();
        }

        if (intentCommand.getConfidence() != null
                && intentCommand.getConfidence() < properties.getConfidenceThreshold()) {
            return (R) ProcessingResponse.rejected(
                    intentCommand.getCommandType(),
                    intentCommand.getCorrelationId(),
                    properties.getLowConfidenceMessage()
            );
        }

        return next.invoke();
    }
}
