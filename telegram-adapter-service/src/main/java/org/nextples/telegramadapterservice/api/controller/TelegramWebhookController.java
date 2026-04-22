package org.nextples.telegramadapterservice.api.controller;

import lombok.RequiredArgsConstructor;
import org.nextples.telegramadapterservice.api.dto.request.TelegramWebhookUpdate;
import org.nextples.telegramadapterservice.application.service.HandleTelegramWebhookService;
import org.nextples.telegramadapterservice.common.util.ApiPaths;
import org.nextples.telegramadapterservice.common.util.TelegramHeaderNames;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_BASE)
@RequiredArgsConstructor
public class TelegramWebhookController {

    private final HandleTelegramWebhookService handleTelegramWebhookService;

    @PostMapping("/telegram/webhook")
    public ResponseEntity<Void> handleWebhook(
            @RequestHeader(value = TelegramHeaderNames.X_TELEGRAM_WEBHOOK_SECRET, required = false) String webhookSecret,
            @RequestHeader(value = TelegramHeaderNames.X_CORRELATION_ID, required = false) String correlationId,
            @RequestBody TelegramWebhookUpdate update
    ) {
        handleTelegramWebhookService.handle(update, webhookSecret, correlationId);
        return ResponseEntity.ok().build();
    }
}
