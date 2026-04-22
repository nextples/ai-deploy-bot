package org.nextples.intentprocessor.service.pipeline.middleware;

import an.awesome.pipelinr.Command;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.nextples.intentprocessor.common.util.BotMessageCatalog;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.service.pipeline.commands.AbstractIntentCommand;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
@RequiredArgsConstructor
public class ValidationMiddleware implements Command.Middleware {

    private final Validator validator;

    @Override
    @SuppressWarnings("unchecked")
    public <R, C extends Command<R>> R invoke(C command, Next<R> next) {
        if (!(command instanceof AbstractIntentCommand intentCommand)) {
            return next.invoke();
        }

        Set<ConstraintViolation<AbstractIntentCommand>> violations = validator.validate(intentCommand);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));
            return (R) ProcessingResponse.rejected(
                    intentCommand.getCommandType(),
                    intentCommand.getCorrelationId(),
                    BotMessageCatalog.VALIDATION_FAILED_PREFIX + message
            );
        }

        return next.invoke();
    }
}
