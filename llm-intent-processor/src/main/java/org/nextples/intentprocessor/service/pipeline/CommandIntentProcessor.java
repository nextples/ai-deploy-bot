package org.nextples.intentprocessor.service.pipeline;

import an.awesome.pipelinr.Pipeline;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nextples.intentprocessor.common.util.BotMessageCatalog;
import org.nextples.intentprocessor.common.util.LogMessageCatalog;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.service.pipeline.dispatch.IntentCommandFactory;
import org.nextples.intentprocessor.service.pipeline.dispatch.IntentCommandRegistry;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommandIntentProcessor {

    private final Pipeline pipeline;
    private final IntentCommandRegistry registry;

    public ProcessingResponse process(ProcessingRequest request, NluResult nlu) {
        if (nlu == null || nlu.getIntent() == null) {
            return ProcessingResponse.notRecognized(request.getCorrelationId(), BotMessageCatalog.REQUEST_NOT_RECOGNIZED);
        }

        IntentCommandFactory factory = registry.get(nlu.getIntent());
        if (factory == null) {
            log.warn(LogMessageCatalog.NO_SUPPORTED_FACTORY_REGISTERED, nlu.getIntent());
            return ProcessingResponse.notRecognized(
                    request.getCorrelationId(),
                    nlu.getResponse() != null ? nlu.getResponse() : BotMessageCatalog.COMMAND_NOT_SUPPORTED
            );
        }

        log.info(LogMessageCatalog.PROCESSING_INTENT, nlu.getIntent(), nlu.getConfidence());
        return factory.create(request, nlu).execute(pipeline);
    }
}
