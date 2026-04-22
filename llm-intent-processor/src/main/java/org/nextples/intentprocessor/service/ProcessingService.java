package org.nextples.intentprocessor.service;

import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.nextples.intentprocessor.context.service.ConversationContextService;
import org.nextples.intentprocessor.context.service.ConversationContextSession;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.service.llm.LlmIntentProvider;
import org.nextples.intentprocessor.service.pipeline.CommandIntentProcessor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ProcessingService {

    private static final String DEFAULT_SOURCE_CHANNEL = "telegram";

    private final LlmIntentProvider llmIntentProvider;
    private final CommandIntentProcessor processor;
    private final ConversationContextService conversationContextService;

    public ProcessingResponse process(ProcessingRequest request) {
        ProcessingRequest normalizedRequest = normalize(request);
        ConversationContextSession session = conversationContextService.prepare(normalizedRequest);
        NluResult nlu = llmIntentProvider.recognize(session.request());
        NluResult resolvedNlu = conversationContextService.resolve(session, nlu);
        ProcessingResponse response = processor.process(session.request(), resolvedNlu);
        conversationContextService.update(session, resolvedNlu, response);
        return response;
    }

    private ProcessingRequest normalize(ProcessingRequest request) {
        if (!StringUtils.hasText(request.getCorrelationId())) {
            request.setCorrelationId(UUID.randomUUID().toString());
        }
        if (request.getTimestamp() == null) {
            request.setTimestamp(Instant.now());
        }
        if (!StringUtils.hasText(request.getSourceChannel())) {
            request.setSourceChannel(DEFAULT_SOURCE_CHANNEL);
        }
        return request;
    }
}
