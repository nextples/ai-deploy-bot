package org.nextples.telegramadapterservice.infrastructure.webhook;

import lombok.RequiredArgsConstructor;
import org.nextples.telegramadapterservice.common.util.ErrorMessageCatalog;
import org.nextples.telegramadapterservice.config.TelegramBotProperties;
import org.nextples.telegramadapterservice.domain.exception.WebhookAuthenticationException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class TelegramWebhookSecretValidator {

    private final TelegramBotProperties properties;

    public void validate(String providedSecret) {
        if (!StringUtils.hasText(properties.getWebhookSecret())) {
            return;
        }
        if (!properties.getWebhookSecret().equals(providedSecret)) {
            throw new WebhookAuthenticationException(ErrorMessageCatalog.INVALID_TELEGRAM_WEBHOOK_SECRET);
        }
    }
}
