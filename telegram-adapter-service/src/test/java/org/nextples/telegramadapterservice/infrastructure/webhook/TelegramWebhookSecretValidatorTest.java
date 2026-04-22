package org.nextples.telegramadapterservice.infrastructure.webhook;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.nextples.telegramadapterservice.config.TelegramBotProperties;
import org.nextples.telegramadapterservice.domain.exception.WebhookAuthenticationException;

class TelegramWebhookSecretValidatorTest {

    @Test
    void shouldAcceptMatchingSecret() {
        TelegramBotProperties properties = new TelegramBotProperties();
        properties.setWebhookSecret("secret");
        TelegramWebhookSecretValidator validator = new TelegramWebhookSecretValidator(properties);

        assertThatCode(() -> validator.validate("secret")).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectInvalidSecret() {
        TelegramBotProperties properties = new TelegramBotProperties();
        properties.setWebhookSecret("secret");
        TelegramWebhookSecretValidator validator = new TelegramWebhookSecretValidator(properties);

        assertThatThrownBy(() -> validator.validate("wrong"))
                .isInstanceOf(WebhookAuthenticationException.class);
    }
}
