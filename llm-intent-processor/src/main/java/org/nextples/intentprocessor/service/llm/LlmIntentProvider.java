package org.nextples.intentprocessor.service.llm;

import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.model.NluResult;

public interface LlmIntentProvider {
    NluResult recognize(ProcessingRequest request);
}
