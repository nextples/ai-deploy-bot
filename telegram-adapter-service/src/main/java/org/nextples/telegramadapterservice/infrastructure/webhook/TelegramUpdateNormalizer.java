package org.nextples.telegramadapterservice.infrastructure.webhook;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.nextples.telegramadapterservice.api.dto.request.TelegramWebhookUpdate;
import org.nextples.telegramadapterservice.common.util.ErrorMessageCatalog;
import org.nextples.telegramadapterservice.domain.exception.WebhookValidationException;
import org.nextples.telegramadapterservice.domain.model.NormalizedTelegramMessage;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class TelegramUpdateNormalizer {

    private static final String SOURCE_CHANNEL = "telegram";

    public Optional<NormalizedTelegramMessage> normalize(TelegramWebhookUpdate update, String correlationId) {
        if (update == null || update.getMessage() == null) {
            return Optional.empty();
        }

        TelegramWebhookUpdate.TelegramMessage message = update.getMessage();
        if (message.getFrom() == null || message.getFrom().getId() == null) {
            throw new WebhookValidationException(ErrorMessageCatalog.TELEGRAM_SENDER_ID_MISSING);
        }
        if (message.getChat() == null || message.getChat().getId() == null) {
            throw new WebhookValidationException(ErrorMessageCatalog.TELEGRAM_CHAT_ID_MISSING);
        }
        if (message.getMessageId() == null) {
            throw new WebhookValidationException(ErrorMessageCatalog.TELEGRAM_MESSAGE_ID_MISSING);
        }

        return Optional.of(NormalizedTelegramMessage.builder()
                .telegramUserId(String.valueOf(message.getFrom().getId()))
                .chatId(String.valueOf(message.getChat().getId()))
                .messageId(String.valueOf(message.getMessageId()))
                .text(message.getText())
                .correlationId(StringUtils.hasText(correlationId) ? correlationId : UUID.randomUUID().toString())
                .timestamp(message.getDate() != null
                        ? Instant.ofEpochSecond(message.getDate())
                        : Instant.now())
                .sourceChannel(SOURCE_CHANNEL)
                .chatType(message.getChat().getType())
                .replyToMessageId(message.getReplyToMessage() != null && message.getReplyToMessage().getMessageId() != null
                        ? String.valueOf(message.getReplyToMessage().getMessageId())
                        : null)
                .updateId(update.getUpdateId())
                .build());
    }
}
