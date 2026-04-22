package org.nextples.intentprocessor.service.pipeline.commands.example;

import an.awesome.pipelinr.Command;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nextples.intentprocessor.common.util.LogMessageCatalog;
import org.nextples.intentprocessor.service.llm.LlmProvider;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Order(10)
@RequiredArgsConstructor
public class HelpEnrichmentMiddleware implements Command.Middleware {

    @SuppressWarnings("unused")
    private final LlmProvider llmProvider;

    @Override
    public <R, C extends Command<R>> R invoke(C command, Next<R> next) {
        if (command instanceof HelpCommand) {
            log.info(LogMessageCatalog.PREDEFINED_HELP_RESPONSE);
        }
        return next.invoke();
    }
}
