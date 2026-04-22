package org.nextples.telegramadapterservice.infrastructure.intent;

import org.nextples.telegramadapterservice.domain.model.NormalizedTelegramMessage;
import org.nextples.telegramadapterservice.infrastructure.intent.dto.IntentProcessorResponse;

public interface LlmIntentProcessorClient {

    IntentProcessorResponse process(NormalizedTelegramMessage message);
}
