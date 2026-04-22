package org.nextples.telegramadapterservice.infrastructure.telegram.polling;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nextples.telegramadapterservice.api.dto.request.TelegramWebhookUpdate;
import org.nextples.telegramadapterservice.application.service.HandleTelegramUpdateService;
import org.nextples.telegramadapterservice.common.util.LogMessageCatalog;
import org.nextples.telegramadapterservice.config.TelegramBotProperties;
import org.nextples.telegramadapterservice.domain.exception.TelegramDeliveryException;
import org.nextples.telegramadapterservice.infrastructure.telegram.TelegramBotClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "telegram.bot.polling", name = "enabled", havingValue = "true")
public class TelegramUpdatesPollingScheduler {

    private final TelegramBotProperties properties;
    private final TelegramBotClient telegramBotClient;
    private final HandleTelegramUpdateService handleTelegramUpdateService;
    private final AtomicLong nextOffset = new AtomicLong(-1L);

    @Scheduled(
            initialDelayString = "${telegram.bot.polling.initial-delay-ms:2000}",
            fixedDelayString = "${telegram.bot.polling.fixed-delay-ms:5000}"
    )
    public void poll() {
        if (!StringUtils.hasText(properties.getToken())) {
            log.warn(LogMessageCatalog.POLLING_ITERATION_SKIPPED);
            return;
        }

        Long offset = nextOffset.get() > 0 ? nextOffset.get() : null;
        List<TelegramWebhookUpdate> updates;
        try {
            updates = telegramBotClient.getUpdates(
                    offset,
                    properties.getPolling().getMaxUpdatesPerRequest(),
                    properties.getPolling().getTimeoutSeconds()
            );
        } catch (TelegramDeliveryException exception) {
            log.warn(LogMessageCatalog.POLLING_ITERATION_FAILED, exception.getMessage());
            log.debug(LogMessageCatalog.POLLING_FETCH_FAILED, exception);
            return;
        }

        for (TelegramWebhookUpdate update : updates) {
            try {
                handleTelegramUpdateService.handle(update, null);
            } catch (RuntimeException exception) {
                log.error(LogMessageCatalog.POLLED_UPDATE_HANDLING_FAILED, update.getUpdateId(), exception);
            }

            if (update.getUpdateId() != null) {
                nextOffset.set(update.getUpdateId() + 1);
            }
        }
    }
}
