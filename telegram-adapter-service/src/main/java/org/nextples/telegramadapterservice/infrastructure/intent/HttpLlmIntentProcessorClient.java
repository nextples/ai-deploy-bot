package org.nextples.telegramadapterservice.infrastructure.intent;

import lombok.RequiredArgsConstructor;
import org.nextples.telegramadapterservice.common.util.ErrorMessageCatalog;
import org.nextples.telegramadapterservice.config.IntentProcessorClientProperties;
import org.nextples.telegramadapterservice.domain.exception.IntentProcessorClientException;
import org.nextples.telegramadapterservice.domain.model.NormalizedTelegramMessage;
import org.nextples.telegramadapterservice.infrastructure.intent.dto.IntentProcessorRequest;
import org.nextples.telegramadapterservice.infrastructure.intent.dto.IntentProcessorResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class HttpLlmIntentProcessorClient implements LlmIntentProcessorClient {

    private final RestClient intentProcessorRestClient;
    private final IntentProcessorClientProperties properties;

    @Override
    public IntentProcessorResponse process(NormalizedTelegramMessage message) {
        IntentProcessorRequest request = new IntentProcessorRequest();
        request.setTelegramUserId(message.getTelegramUserId());
        request.setChatId(message.getChatId());
        request.setMessageId(message.getMessageId());
        request.setText(message.getText());
        request.setCorrelationId(message.getCorrelationId());
        request.setTimestamp(message.getTimestamp());
        request.setSourceChannel(message.getSourceChannel());
        request.setChatType(message.getChatType());
        request.setReplyToMessageId(message.getReplyToMessageId());
        request.setUpdateId(message.getUpdateId());

        try {
            return intentProcessorRestClient.post()
                    .uri(properties.getProcessPath())
                    .body(request)
                    .retrieve()
                    .body(IntentProcessorResponse.class);
        } catch (RestClientException exception) {
            throw new IntentProcessorClientException(ErrorMessageCatalog.FAILED_TO_CALL_LLM_INTENT_PROCESSOR, exception);
        }
    }
}
