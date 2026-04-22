package org.nextples.telegramadapterservice.infrastructure.telegram.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TelegramDeleteWebhookRequest(
        @JsonProperty("drop_pending_updates")
        boolean dropPendingUpdates
) {
}
