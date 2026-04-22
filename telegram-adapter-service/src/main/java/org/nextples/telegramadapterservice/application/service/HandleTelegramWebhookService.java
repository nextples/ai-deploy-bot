package org.nextples.telegramadapterservice.application.service;

import lombok.RequiredArgsConstructor;
import org.nextples.telegramadapterservice.api.dto.request.TelegramWebhookUpdate;
import org.nextples.telegramadapterservice.infrastructure.webhook.TelegramWebhookSecretValidator;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HandleTelegramWebhookService {

    private final TelegramWebhookSecretValidator secretValidator;
    private final HandleTelegramUpdateService handleTelegramUpdateService;

    public void handle(TelegramWebhookUpdate update, String webhookSecret, String correlationId) {
        secretValidator.validate(webhookSecret);
        handleTelegramUpdateService.handle(update, correlationId);
    }
}
