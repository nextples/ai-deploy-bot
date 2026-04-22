package org.nextples.telegramadapterservice.infrastructure.telegram.polling;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nextples.telegramadapterservice.common.util.LogMessageCatalog;
import org.nextples.telegramadapterservice.config.TelegramBotProperties;
import org.nextples.telegramadapterservice.infrastructure.telegram.TelegramBotClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "telegram.bot.polling", name = "enabled", havingValue = "true")
public class TelegramPollingLifecycle {

    private final TelegramBotProperties properties;
    private final TelegramBotClient telegramBotClient;

    @EventListener(ApplicationReadyEvent.class)
    public void switchBotToPollingMode() {
        if (!StringUtils.hasText(properties.getToken())) {
            log.warn(LogMessageCatalog.POLLING_STARTUP_SKIPPED);
            return;
        }

        telegramBotClient.deleteWebhook(properties.getPolling().isDropPendingUpdatesOnStartup());
        log.info(
                LogMessageCatalog.POLLING_MODE_ENABLED,
                properties.getPolling().isDropPendingUpdatesOnStartup()
        );
    }
}
