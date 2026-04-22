package org.nextples.intentprocessor.service.pipeline.middleware;

import an.awesome.pipelinr.Command;
import lombok.extern.slf4j.Slf4j;
import org.nextples.intentprocessor.common.util.LogMessageCatalog;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.service.pipeline.commands.AbstractIntentCommand;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Order(1)
public class CorrelationLoggingMiddleware implements Command.Middleware {

    private static final String CORRELATION_ID = "correlationId";

    @Override
    public <R, C extends Command<R>> R invoke(C command, Next<R> next) {
        if (!(command instanceof AbstractIntentCommand intentCommand)) {
            return next.invoke();
        }

        MDC.put(CORRELATION_ID, intentCommand.getCorrelationId());
        try {
            log.info(
                    LogMessageCatalog.EXECUTING_COMMAND,
                    intentCommand.getCommandType(),
                    intentCommand.getTelegramUserId(),
                    intentCommand.getChatId(),
                    intentCommand.getConfidence()
            );
            R result = next.invoke();
            if (result instanceof ProcessingResponse response) {
                log.info(LogMessageCatalog.COMMAND_COMPLETED, intentCommand.getCommandType(), response.getStatus());
            }
            return result;
        } catch (RuntimeException exception) {
            log.error(LogMessageCatalog.COMMAND_FAILED, intentCommand.getCommandType(), exception.getMessage(), exception);
            throw exception;
        } finally {
            MDC.remove(CORRELATION_ID);
        }
    }
}
