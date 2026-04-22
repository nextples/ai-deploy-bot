package org.nextples.intentprocessor.service.llm;

import org.nextples.intentprocessor.model.NluResult;

public interface NluService {
    NluResult parse(String text, String context);
}
