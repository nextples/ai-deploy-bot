package org.nextples.intentprocessor.service.llm;

import org.nextples.intentprocessor.dto.LlmRequest;
import org.nextples.intentprocessor.dto.LlmResponse;

public interface LlmProvider {
    LlmResponse complete(LlmRequest request);
    boolean isAvailable();
}
