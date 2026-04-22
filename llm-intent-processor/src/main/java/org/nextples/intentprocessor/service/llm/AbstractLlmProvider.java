package org.nextples.intentprocessor.service.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.nextples.intentprocessor.common.util.ErrorMessageCatalog;
import org.nextples.intentprocessor.common.util.LogMessageCatalog;
import org.nextples.intentprocessor.dto.LlmRequest;
import org.nextples.intentprocessor.dto.LlmResponse;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;

@Slf4j
public abstract class AbstractLlmProvider implements LlmProvider {

    protected final ObjectMapper objectMapper;

    protected AbstractLlmProvider(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    @Retryable(
            retryFor = RuntimeException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public LlmResponse complete(LlmRequest request) {
        long startTime = System.currentTimeMillis();
        try {
            validateRequest(request);
            LlmResponse response = sendLlmRequest(request);
            response.setResponseTimeMs(System.currentTimeMillis() - startTime);
            log.info(LogMessageCatalog.LLM_RESPONDED, response.getResponseTimeMs());
            return response;
        } catch (Exception exception) {
            log.warn(LogMessageCatalog.LLM_REQUEST_FAILED, exception.getMessage());
            throw new RuntimeException(exception);
        }
    }

    @Recover
    public LlmResponse recoverComplete(RuntimeException exception, LlmRequest request) {
        log.error(LogMessageCatalog.ALL_LLM_RETRIES_EXHAUSTED, exception.getMessage());
        return LlmResponse.error(ErrorMessageCatalog.llmUnavailableAfterRetries(exception.getMessage()));
    }

    protected abstract LlmResponse sendLlmRequest(LlmRequest request) throws Exception;

    protected void validateRequest(LlmRequest request) {
        if (request.getPrompt() == null && request.getMessage() == null) {
            throw new IllegalArgumentException(ErrorMessageCatalog.LLM_REQUEST_REQUIRES_PROMPT_OR_MESSAGE);
        }
    }
}
