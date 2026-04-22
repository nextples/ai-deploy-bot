package org.nextples.telegramadapterservice.infrastructure.telegram.polling;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nextples.telegramadapterservice.api.dto.request.TelegramWebhookUpdate;
import org.nextples.telegramadapterservice.application.service.HandleTelegramUpdateService;
import org.nextples.telegramadapterservice.config.TelegramBotProperties;
import org.nextples.telegramadapterservice.domain.exception.TelegramDeliveryException;
import org.nextples.telegramadapterservice.infrastructure.telegram.TelegramBotClient;

class TelegramUpdatesPollingSchedulerTest {

    private TelegramBotProperties properties;
    private TelegramBotClient telegramBotClient;
    private HandleTelegramUpdateService handleTelegramUpdateService;
    private TelegramUpdatesPollingScheduler scheduler;

    @BeforeEach
    void setUp() {
        properties = new TelegramBotProperties();
        properties.setToken("telegram-token");
        telegramBotClient = mock(TelegramBotClient.class);
        handleTelegramUpdateService = mock(HandleTelegramUpdateService.class);
        scheduler = new TelegramUpdatesPollingScheduler(properties, telegramBotClient, handleTelegramUpdateService);
    }

    @Test
    void shouldNotThrowWhenFetchFails() {
        when(telegramBotClient.getUpdates(null, 20, 10))
                .thenThrow(new TelegramDeliveryException("Failed to fetch Telegram updates.", new RuntimeException("timeout")));

        assertThatCode(() -> scheduler.poll()).doesNotThrowAnyException();
        verify(handleTelegramUpdateService, never()).handle(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void shouldAdvanceOffsetAfterSuccessfulPoll() {
        TelegramWebhookUpdate update = new TelegramWebhookUpdate();
        update.setUpdateId(101L);

        when(telegramBotClient.getUpdates(null, 20, 10)).thenReturn(List.of(update));
        when(telegramBotClient.getUpdates(102L, 20, 10)).thenReturn(List.of());

        scheduler.poll();
        scheduler.poll();

        verify(handleTelegramUpdateService).handle(update, null);
        verify(telegramBotClient).getUpdates(102L, 20, 10);
    }
}
