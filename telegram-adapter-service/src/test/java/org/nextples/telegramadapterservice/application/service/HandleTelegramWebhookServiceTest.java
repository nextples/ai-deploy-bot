package org.nextples.telegramadapterservice.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nextples.telegramadapterservice.api.dto.request.TelegramWebhookUpdate;
import org.nextples.telegramadapterservice.domain.exception.IntentProcessorClientException;
import org.nextples.telegramadapterservice.domain.model.NormalizedTelegramMessage;
import org.nextples.telegramadapterservice.infrastructure.intent.LlmIntentProcessorClient;
import org.nextples.telegramadapterservice.infrastructure.intent.dto.IntentProcessorResponse;
import org.nextples.telegramadapterservice.infrastructure.intent.dto.IntentProcessorStatus;
import org.nextples.telegramadapterservice.infrastructure.telegram.TelegramBotClient;
import org.nextples.telegramadapterservice.infrastructure.webhook.TelegramUpdateNormalizer;

class HandleTelegramUpdateServiceTest {

    private TelegramUpdateNormalizer normalizer;
    private LlmIntentProcessorClient intentProcessorClient;
    private TelegramResponseFormatter responseFormatter;
    private TelegramBotClient telegramBotClient;
    private HandleTelegramUpdateService service;

    @BeforeEach
    void setUp() {
        normalizer = mock(TelegramUpdateNormalizer.class);
        intentProcessorClient = mock(LlmIntentProcessorClient.class);
        responseFormatter = mock(TelegramResponseFormatter.class);
        telegramBotClient = mock(TelegramBotClient.class);
        service = new HandleTelegramUpdateService(normalizer, intentProcessorClient, responseFormatter, telegramBotClient);
    }

    @Test
    void shouldCallIntentProcessorAndSendFormattedResponse() {
        TelegramWebhookUpdate update = new TelegramWebhookUpdate();
        NormalizedTelegramMessage normalizedMessage = normalizedMessage("Запусти релиз в test");
        IntentProcessorResponse response = new IntentProcessorResponse();
        response.setStatus(IntentProcessorStatus.SUCCESS);
        response.setMessage("Релиз инициирован.");
        response.setMetadata(Map.of("pipelineId", 42));

        when(normalizer.normalize(update, "corr-1")).thenReturn(Optional.of(normalizedMessage));
        when(intentProcessorClient.process(normalizedMessage)).thenReturn(response);
        when(responseFormatter.format(response)).thenReturn("Релиз инициирован.\nPipeline ID: 42");

        service.handle(update, "corr-1");

        verify(intentProcessorClient).process(normalizedMessage);
        verify(telegramBotClient).sendMessage("2002", "Релиз инициирован.\nPipeline ID: 42");
    }

    @Test
    void shouldSendSafeMessageWhenIntentProcessorFails() {
        TelegramWebhookUpdate update = new TelegramWebhookUpdate();
        NormalizedTelegramMessage normalizedMessage = normalizedMessage("/help");

        when(normalizer.normalize(update, "corr-1")).thenReturn(Optional.of(normalizedMessage));
        when(intentProcessorClient.process(normalizedMessage)).thenThrow(
                new IntentProcessorClientException("boom", new RuntimeException("timeout"))
        );

        service.handle(update, "corr-1");

        verify(telegramBotClient).sendMessage("2002", "Не удалось обработать сообщение. Попробуйте позже.");
    }

    @Test
    void shouldIgnoreUnsupportedUpdate() {
        TelegramWebhookUpdate update = new TelegramWebhookUpdate();
        when(normalizer.normalize(update, "corr-1")).thenReturn(Optional.empty());

        service.handle(update, "corr-1");

        verify(intentProcessorClient, never()).process(any());
        verify(telegramBotClient, never()).sendMessage(any(), any());
    }

    @Test
    void shouldSendSafeMessageForEmptyText() {
        TelegramWebhookUpdate update = new TelegramWebhookUpdate();
        NormalizedTelegramMessage normalizedMessage = normalizedMessage(" ");

        when(normalizer.normalize(update, "corr-1")).thenReturn(Optional.of(normalizedMessage));

        service.handle(update, "corr-1");

        verify(intentProcessorClient, never()).process(any());
        verify(telegramBotClient).sendMessage("2002", "Сейчас поддерживаются только непустые текстовые сообщения.");
    }

    private NormalizedTelegramMessage normalizedMessage(String text) {
        return NormalizedTelegramMessage.builder()
                .telegramUserId("1001")
                .chatId("2002")
                .messageId("3003")
                .text(text)
                .correlationId("corr-1")
                .timestamp(Instant.parse("2026-04-15T12:00:00Z"))
                .build();
    }
}
