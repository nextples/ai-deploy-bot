package org.nextples.telegramadapterservice.infrastructure.webhook;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.nextples.telegramadapterservice.api.dto.request.TelegramWebhookUpdate;

class TelegramUpdateNormalizerTest {

    private final TelegramUpdateNormalizer normalizer = new TelegramUpdateNormalizer();

    @Test
    void shouldNormalizeTextMessage() {
        TelegramWebhookUpdate update = textUpdate("Запусти релиз в test");

        var normalized = normalizer.normalize(update, "corr-1");

        assertThat(normalized).isPresent();
        assertThat(normalized.orElseThrow().getTelegramUserId()).isEqualTo("1001");
        assertThat(normalized.orElseThrow().getChatId()).isEqualTo("2002");
        assertThat(normalized.orElseThrow().getMessageId()).isEqualTo("3003");
        assertThat(normalized.orElseThrow().getText()).isEqualTo("Запусти релиз в test");
        assertThat(normalized.orElseThrow().getCorrelationId()).isEqualTo("corr-1");
        assertThat(normalized.orElseThrow().getTimestamp()).isEqualTo(Instant.ofEpochSecond(1_744_720_000L));
        assertThat(normalized.orElseThrow().getSourceChannel()).isEqualTo("telegram");
        assertThat(normalized.orElseThrow().getChatType()).isEqualTo("private");
        assertThat(normalized.orElseThrow().getReplyToMessageId()).isEqualTo("3002");
        assertThat(normalized.orElseThrow().getUpdateId()).isEqualTo(4004L);
    }

    @Test
    void shouldReturnEmptyForUnsupportedUpdate() {
        TelegramWebhookUpdate update = new TelegramWebhookUpdate();

        var normalized = normalizer.normalize(update, "corr-1");

        assertThat(normalized).isEmpty();
    }

    private TelegramWebhookUpdate textUpdate(String text) {
        TelegramWebhookUpdate update = new TelegramWebhookUpdate();
        TelegramWebhookUpdate.TelegramMessage message = new TelegramWebhookUpdate.TelegramMessage();
        TelegramWebhookUpdate.TelegramMessage replyToMessage = new TelegramWebhookUpdate.TelegramMessage();
        TelegramWebhookUpdate.TelegramUser user = new TelegramWebhookUpdate.TelegramUser();
        TelegramWebhookUpdate.TelegramChat chat = new TelegramWebhookUpdate.TelegramChat();
        user.setId(1001L);
        chat.setId(2002L);
        chat.setType("private");
        replyToMessage.setMessageId(3002L);
        message.setMessageId(3003L);
        message.setDate(1_744_720_000);
        message.setText(text);
        message.setReplyToMessage(replyToMessage);
        message.setFrom(user);
        message.setChat(chat);
        update.setUpdateId(4004L);
        update.setMessage(message);
        return update;
    }
}
