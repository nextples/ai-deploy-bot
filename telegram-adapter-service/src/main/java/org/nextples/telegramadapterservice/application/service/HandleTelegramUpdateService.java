package org.nextples.telegramadapterservice.application.service;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nextples.telegramadapterservice.api.dto.request.TelegramWebhookUpdate;
import org.nextples.telegramadapterservice.common.util.BotMessageCatalog;
import org.nextples.telegramadapterservice.common.util.LogMessageCatalog;
import org.nextples.telegramadapterservice.domain.exception.IntentProcessorClientException;
import org.nextples.telegramadapterservice.domain.model.NormalizedTelegramMessage;
import org.nextples.telegramadapterservice.infrastructure.intent.LlmIntentProcessorClient;
import org.nextples.telegramadapterservice.infrastructure.intent.dto.IntentProcessorResponse;
import org.nextples.telegramadapterservice.infrastructure.telegram.TelegramBotClient;
import org.nextples.telegramadapterservice.infrastructure.webhook.TelegramUpdateNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class HandleTelegramUpdateService {

    private final TelegramUpdateNormalizer normalizer;
    private final LlmIntentProcessorClient intentProcessorClient;
    private final TelegramResponseFormatter responseFormatter;
    private final TelegramBotClient telegramBotClient;

    public void handle(TelegramWebhookUpdate update, String correlationId) {
        Optional<NormalizedTelegramMessage> normalizedMessage = normalizer.normalize(update, correlationId);
        if (normalizedMessage.isEmpty()) {
            log.info(LogMessageCatalog.IGNORING_UNSUPPORTED_UPDATE);
            return;
        }

        NormalizedTelegramMessage message = normalizedMessage.get();
        if (!StringUtils.hasText(message.getText())) {
            telegramBotClient.sendMessage(message.getChatId(), BotMessageCatalog.EMPTY_TEXT_MESSAGE);
            return;
        }

        try {
            IntentProcessorResponse response = intentProcessorClient.process(message);
            telegramBotClient.sendMessage(message.getChatId(), responseFormatter.format(response));
        } catch (IntentProcessorClientException exception) {
            log.error(LogMessageCatalog.INTENT_PROCESSOR_CALL_FAILED, message.getCorrelationId(), exception);
            telegramBotClient.sendMessage(message.getChatId(), BotMessageCatalog.DOWNSTREAM_ERROR_MESSAGE);
        }
    }
}
